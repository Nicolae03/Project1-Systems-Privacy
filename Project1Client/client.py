#!/usr/bin/env python3
import argparse, json, sys
import requests
from tabulate import tabulate

BASE = "http://127.0.0.1:8000"

def pretty(o):
    return json.dumps(o, indent=2, ensure_ascii=False)

# ---------- LINKAGE ----------
def linkage(prefix=3, sample=10, use_anon=False):
    url = f"{BASE}/api/linkage/run"
    params = {"prefix": prefix, "sample": sample, "useAnon": str(use_anon).lower()}
    r = requests.post(url, params=params, timeout=30)
    r.raise_for_status()
    data = r.json()
    print(pretty(data))

# ---------- K-ANON ----------
def kanon_run():
    r = requests.post(f"{BASE}/api/kanon/run", timeout=60)
    r.raise_for_status()
    print(pretty(r.json()))

# ---------- DP ----------
def dp_budget():
    r = requests.get(f"{BASE}/api/dp/budget", timeout=10)
    r.raise_for_status()
    print(pretty(r.json()))

def dp_budget_reset(to=5.0):
    r = requests.post(f"{BASE}/api/dp/budget/reset", params={"to": to}, timeout=10)
    r.raise_for_status()
    print(pretty(r.json()))

def dp_count(table, **filters):
    payload = {"table": table, "filters": filters}
    r = requests.post(f"{BASE}/api/dp/count", json=payload, timeout=30)
    r.raise_for_status()
    print(pretty(r.json()))

def dp_avg(table, column, lower, upper, **filters):
    payload = {
        "table": table, "column": column,
        "lowerBound": float(lower), "upperBound": float(upper),
        "filters": filters
    }
    r = requests.post(f"{BASE}/api/dp/avg", json=payload, timeout=30)
    r.raise_for_status()
    print(pretty(r.json()))

def dp_hist(table, group_by, **filters):
    payload = {"table": table, "groupBy": group_by, "filters": filters}
    r = requests.post(f"{BASE}/api/dp/hist", json=payload, timeout=60)
    if r.status_code != 200:
        print(r.status_code, r.text); r.raise_for_status()
    data = r.json()
    # tabela bonita
    rows = [(b["key"], b["exact"], b["noised"]) for b in data["bins"]]
    print(tabulate(rows, headers=["key", "exact", "noised"], tablefmt="github"))
    print(pretty({k:v for k,v in data.items() if k!="bins"}))

# ---------- CLI ----------
def main():
    ap = argparse.ArgumentParser(description="PdS Project1 Client")
    sub = ap.add_subparsers(dest="cmd", required=True)

    s = sub.add_parser("linkage"); 
    s.add_argument("--prefix", type=int, default=3)
    s.add_argument("--sample", type=int, default=10)
    s.add_argument("--anon", action="store_true")

    sub.add_parser("kanon-run")

    sub.add_parser("dp-budget")
    s = sub.add_parser("dp-budget-reset"); s.add_argument("--to", type=float, default=5.0)

    s = sub.add_parser("dp-count")
    s.add_argument("--table", required=True, choices=["med","work","anon"])
    s.add_argument("--filters", default="{}",
                   help='JSON com filtros de igualdade, e.g. \'{"gender":"Female"}\' ')

    s = sub.add_parser("dp-avg")
    s.add_argument("--table", required=True, choices=["med","work","anon"])
    s.add_argument("--column", required=True)
    s.add_argument("--lower", required=True, type=float)
    s.add_argument("--upper", required=True, type=float)
    s.add_argument("--filters", default="{}")

    s = sub.add_parser("dp-hist")
    s.add_argument("--table", required=True, choices=["med","work","anon"])
    s.add_argument("--group-by", required=True)
    s.add_argument("--filters", default="{}")

    args = ap.parse_args()

    try:
        if args.cmd == "linkage":
            linkage(prefix=args.prefix, sample=args.sample, use_anon=args.anon)
        elif args.cmd == "kanon-run":
            kanon_run()
        elif args.cmd == "dp-budget":
            dp_budget()
        elif args.cmd == "dp-budget-reset":
            dp_budget_reset(args.to)
        elif args.cmd == "dp-count":
            dp_count(args.table, **json.loads(args.filters))
        elif args.cmd == "dp-avg":
            dp_avg(args.table, args.column, args.lower, args.upper, **json.loads(args.filters))
        elif args.cmd == "dp-hist":
            dp_hist(args.table, args.group_by, **json.loads(args.filters))
    except requests.HTTPError as e:
        print("HTTP ERROR:", e.response.status_code, e.response.text)
        sys.exit(1)

if __name__ == "__main__":
    main()



