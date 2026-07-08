#!/usr/bin/env python3
"""
final.xlsx -> PostgreSQL import script

Imports:
- member
- membership_status (single active membership from decision date)
- dues (year columns 2010..2026 where value == 1)

Defaults are set for the DB credentials provided by user, but can be overridden
with command-line args.
"""

from __future__ import annotations

import argparse
import re
from decimal import Decimal
from datetime import datetime, date
from pathlib import Path
from typing import Any

from openpyxl import load_workbook
import psycopg2


def parse_args() -> argparse.Namespace:
    p = argparse.ArgumentParser(description="Import final.xlsx into dernekdb")
    p.add_argument("--file", default="/Users/alddnay/Desktop/yonetim/final.xlsx", help="Path to xlsx file")
    p.add_argument("--host", default="localhost")
    p.add_argument("--port", type=int, default=5433)
    p.add_argument("--user", default="alaaddin")
    p.add_argument("--password", default="Kepler10B*")
    p.add_argument("--db", default="dernekdb")
    p.add_argument("--limit", type=int, default=0, help="Only import first N parsed rows (0 = all)")
    p.add_argument("--dry-run", action="store_true", help="Parse and print summary without writing DB")
    return p.parse_args()


def to_str(v: Any) -> str | None:
    if v is None:
        return None
    s = str(v).strip()
    return s if s else None


def normalize_tckn(v: Any) -> str | None:
    s = to_str(v)
    if not s:
        return None
    digits = re.sub(r"\D", "", s)
    return digits if len(digits) == 11 else None


def normalize_phone(v: Any) -> str | None:
    s = to_str(v)
    if not s:
        return None
    digits = re.sub(r"\D", "", s)
    if not digits:
        return None
    # Common case in sheet: 10-digit mobile without leading 0
    if len(digits) == 10:
        digits = "0" + digits
    return digits[:20]


def parse_tr_date(v: Any) -> date | None:
    if v is None:
        return None
    if isinstance(v, date):
        return v
    s = str(v).strip()
    if not s:
        return None
    for fmt in ("%d.%m.%Y", "%d/%m/%Y", "%Y-%m-%d"):
        try:
            return datetime.strptime(s, fmt).date()
        except ValueError:
            continue
    return None


def split_name(full_name: str | None) -> tuple[str, str]:
    if not full_name:
        return "Bilinmeyen", "Üye"
    parts = full_name.split()
    if len(parts) == 1:
        return parts[0], "-"
    return parts[0], " ".join(parts[1:])


def parse_paid_flag(v: Any) -> bool:
    if v is None:
        return False
    if isinstance(v, (int, float)):
        return int(v) == 1
    s = str(v).strip().lower()
    return s in {"1", "x", "evet", "paid", "odendi", "ödendi"}


DUES_AMOUNT_BY_YEAR = {
    2010: Decimal("25.00"),
    2011: Decimal("25.00"),
    2012: Decimal("25.00"),
    2013: Decimal("25.00"),
    2014: Decimal("30.00"),
    2015: Decimal("30.00"),
    2016: Decimal("30.00"),
    2017: Decimal("30.00"),
    2018: Decimal("40.00"),
    2019: Decimal("40.00"),
    2020: Decimal("50.00"),
    2021: Decimal("60.00"),
    2022: Decimal("80.00"),
    2023: Decimal("100.00"),
    2024: Decimal("300.00"),
    2025: Decimal("400.00"),
}


def main() -> None:
    args = parse_args()
    file_path = Path(args.file)
    if not file_path.exists():
        raise SystemExit(f"Excel dosyası bulunamadı: {file_path}")

    wb = load_workbook(file_path, read_only=True, data_only=True)
    ws = wb[wb.sheetnames[0]]

    header = [to_str(c) for c in next(ws.iter_rows(min_row=1, max_row=1, values_only=True))]
    header_index = {h: i for i, h in enumerate(header) if h}

    required_cols = [
        "Ad Soyad / Temsilci Bilgileri",
        "T.C. Kimlik No",
        "üye no",
        "Telefon No",
        "Cinsiyet",
        "Meslek",
        "Yönetim Kurulu Karar Tarihi",
    ]
    missing = [c for c in required_cols if c not in header_index]
    if missing:
        raise SystemExit(f"Beklenen kolon(lar) bulunamadı: {missing}")

    year_cols = []
    for y in range(2010, 2027):
        ys = str(y)
        if ys in header_index:
            year_cols.append((y, header_index[ys]))

    rows = []
    for r in ws.iter_rows(min_row=2, values_only=True):
        full_name = to_str(r[header_index["Ad Soyad / Temsilci Bilgileri"]])
        national_id = normalize_tckn(r[header_index["T.C. Kimlik No"]])
        member_no_raw = to_str(r[header_index["üye no"]])
        phone = normalize_phone(r[header_index["Telefon No"]])
        gender = to_str(r[header_index["Cinsiyet"]])
        occupation = to_str(r[header_index["Meslek"]])
        karar_tarihi = parse_tr_date(r[header_index["Yönetim Kurulu Karar Tarihi"]])

        if not full_name or not national_id:
            continue

        first_name, last_name = split_name(full_name)
        # member_no alanı çoğunlukla sayısal geliyor. Sayısal sıralama için eksik kalırsa ulusal kimlik
        # numarasını (tam 11 hane) fallback olarak sayısal kullanıyoruz.
        member_number = member_no_raw if member_no_raw else national_id
        decision_info = karar_tarihi.strftime("%d.%m.%Y") if karar_tarihi else None

        paid_years = [y for y, idx in year_cols if parse_paid_flag(r[idx])]
        rows.append(
            {
                "first_name": first_name[:100],
                "last_name": last_name[:100],
                "national_id": national_id,
                "member_number": str(member_number)[:50],
                "nationality": "T.C.",
                "gender": gender[:20] if gender else None,
                "occupation": occupation[:150] if occupation else None,
                "phone_number": phone,
                "decision_info": decision_info,
                "membership_start": karar_tarihi,
                "paid_years": paid_years,
            }
        )

    if args.limit and args.limit > 0:
        rows = rows[:args.limit]

    if args.dry_run:
        dues_count = sum(len(x["paid_years"]) for x in rows)
        print(f"DRY RUN OK - parsed members: {len(rows)}, dues rows to add/check: {dues_count}")
        return

    conn = psycopg2.connect(
        host=args.host,
        port=args.port,
        user=args.user,
        password=args.password,
        dbname=args.db,
    )
    conn.autocommit = False

    inserted_or_updated = 0
    membership_added = 0
    dues_added = 0

    try:
        with conn.cursor() as cur:
            for item in rows:
                cur.execute(
                    """
                    INSERT INTO member (
                        first_name, last_name, national_id, member_no, nationality,
                        gender, occupation, phone_number, decision_info
                    ) VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s)
                    ON CONFLICT (national_id) DO UPDATE
                    SET first_name = EXCLUDED.first_name,
                        last_name = EXCLUDED.last_name,
                        member_no = EXCLUDED.member_no,
                        nationality = EXCLUDED.nationality,
                        gender = EXCLUDED.gender,
                        occupation = EXCLUDED.occupation,
                        phone_number = EXCLUDED.phone_number,
                        decision_info = EXCLUDED.decision_info
                    RETURNING member_id
                    """,
                    (
                        item["first_name"],
                        item["last_name"],
                        item["national_id"],
                        item["member_number"],
                        item["nationality"],
                        item["gender"],
                        item["occupation"],
                        item["phone_number"],
                        item["decision_info"],
                    ),
                )
                member_id = cur.fetchone()[0]
                inserted_or_updated += 1

                if item["membership_start"] is not None:
                    cur.execute(
                        """
                        SELECT 1
                        FROM membership_status
                        WHERE member_id = %s
                          AND start_date = %s
                        LIMIT 1
                        """,
                        (member_id, item["membership_start"]),
                    )
                    exists_ms = cur.fetchone() is not None
                    if not exists_ms:
                        cur.execute(
                            """
                            INSERT INTO membership_status (member_id, start_date, end_date, notes)
                            VALUES (%s, %s, NULL, %s)
                            """,
                            (member_id, item["membership_start"], "Excel import (final.xlsx)"),
                        )
                        membership_added += 1

                for year in item["paid_years"]:
                    amount = DUES_AMOUNT_BY_YEAR.get(year)
                    cur.execute(
                        """
                        SELECT due_id, amount
                        FROM dues
                        WHERE member_id = %s
                          AND year = %s
                        LIMIT 1
                        """,
                        (member_id, year),
                    )
                    existing_dues = cur.fetchone()
                    if existing_dues is None:
                        cur.execute(
                            """
                            INSERT INTO dues (member_id, year, receipt_date, sequence_no, amount)
                            VALUES (%s, %s, NULL, NULL, %s)
                            """,
                            (member_id, year, amount),
                        )
                        dues_added += 1
                    else:
                        due_id, current_amount = existing_dues
                        if amount is not None and current_amount != amount:
                            cur.execute(
                                """
                                UPDATE dues
                                SET amount = %s
                                WHERE due_id = %s
                                """,
                                (amount, due_id),
                            )

        conn.commit()
    except BaseException:
        conn.rollback()
        raise
    finally:
        conn.close()

    print("Import tamamlandı.")
    print(f"Üye insert/update: {inserted_or_updated}")
    print(f"Yeni üyelik kaydı: {membership_added}")
    print(f"Yeni aidat kaydı: {dues_added}")


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("\nImport kullanıcı tarafından durduruldu (Ctrl+C). Açık transaction rollback edildi.")

