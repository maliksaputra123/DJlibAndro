#!/usr/bin/env python3
"""validate_spec.py - Memvalidasi semua JSON Schema dan fixtures Library Spec v1 (S1-S9)."""

import os
import re
import json
import unicodedata

SPEC_DIR = os.path.dirname(os.path.abspath(__file__))
SCHEMAS_DIR = os.path.join(SPEC_DIR, "schemas")
FIXTURES_DIR = os.path.join(SPEC_DIR, "fixtures")


def load_json(path: str):
    with open(path, encoding="utf-8") as f:
        return json.load(f)


def validate_by_schema(data, schema, root_schema=None, path="$"):
    if root_schema is None:
        root_schema = schema
    if "$ref" in schema:
        ref = schema["$ref"]
        assert ref.startswith("#/$defs/"), f"Unsupported ref {ref}"
        key = ref.split("#/$defs/", 1)[1]
        return validate_by_schema(data, root_schema["$defs"][key], root_schema, path)

    errors = []
    t = schema.get("type")
    if t == "object":
        if not isinstance(data, dict):
            return [f"{path}: expected object"]
        for req in schema.get("required", []):
            if req not in data:
                errors.append(f"{path}: missing required '{req}'")
        props = schema.get("properties", {})
        if schema.get("additionalProperties") is False:
            for k in data:
                if k not in props:
                    errors.append(f"{path}: unexpected property '{k}'")
        for k, v in data.items():
            if k in props:
                errors.extend(validate_by_schema(v, props[k], root_schema, f"{path}.{k}"))
    elif t == "array":
        if not isinstance(data, list):
            return [f"{path}: expected array"]
        if "minItems" in schema and len(data) < schema["minItems"]:
            errors.append(f"{path}: minItems {schema['minItems']} violated")
        if "items" in schema:
            for idx, item in enumerate(data):
                errors.extend(validate_by_schema(item, schema["items"], root_schema, f"{path}[{idx}]"))
    elif t == "string":
        if not isinstance(data, str):
            return [f"{path}: expected string"]
        if "minLength" in schema and len(data) < schema["minLength"]:
            errors.append(f"{path}: minLength violated")
        if "maxLength" in schema and len(data) > schema["maxLength"]:
            errors.append(f"{path}: maxLength violated")
        if "pattern" in schema and not re.search(schema["pattern"], data):
            errors.append(f"{path}: pattern '{schema['pattern']}' mismatch on '{data}'")
        if "enum" in schema and data not in schema["enum"]:
            errors.append(f"{path}: '{data}' not in enum {schema['enum']}")
    elif t == "integer":
        if not isinstance(data, int) or isinstance(data, bool):
            return [f"{path}: expected integer"]
        if "const" in schema and data != schema["const"]:
            errors.append(f"{path}: expected const {schema['const']}, got {data}")
    return errors


def format_filename_s4(artist: str, title: str, mix: str, ext: str, audio_hash: str, existing: list[str]) -> str:
    def clean(s: str) -> str:
        s = unicodedata.normalize("NFC", s)
        s = re.sub(r'[<>:"/\\|?*\x00-\x1f]', " ", s)
        s = re.sub(r"\s+", " ", s).strip(" .")
        return s

    a, t, m = clean(artist), clean(title), clean(mix)
    base = f"{a} - {t} ({m})" if m else f"{a} - {t}"
    candidate = f"{base}{ext}"
    if len(candidate) > 150:
        candidate = base[: 150 - len(ext)].rstrip(" .") + ext
    if candidate in existing:
        suffix = f" [{audio_hash[:6]}]"
        max_base = 150 - len(ext) - len(suffix)
        candidate = base[:max_base].rstrip(" .") + suffix + ext
    return candidate


def parse_hlc(ts: str):
    ms_s, cnt_s, dev = ts.split("-", 2)
    return int(ms_s), int(cnt_s, 16), dev


def hlc_receive(local_ms: int, local_state: dict, remote_ts: str):
    r_ms, r_cnt, _ = parse_hlc(remote_ts)
    l_ms, l_cnt, dev = local_state["ms"], local_state["counter"], local_state["dev"]
    drift_warn = abs(r_ms - local_ms) > 60000
    max_ms = max(local_ms, l_ms, r_ms)
    if max_ms == l_ms and max_ms == r_ms:
        cnt = max(l_cnt, r_cnt) + 1
    elif max_ms == l_ms:
        cnt = l_cnt + 1
    elif max_ms == r_ms:
        cnt = r_cnt + 1
    else:
        cnt = 0
    return f"{max_ms:013d}-{cnt:04x}-{dev}", drift_warn


def reconcile_merge(events: list[dict]):
    tags = {}
    crate_ops = {}
    for ev in events:
        key_ord = parse_hlc(ev["ts"])
        if ev["type"] == "track.tagged":
            tid, fld, val = ev["payload"]["id"], ev["payload"]["field"], ev["payload"]["value"]
            cur = tags.setdefault(tid, {})
            if fld not in cur or key_ord > cur[fld][0]:
                cur[fld] = (key_ord, val)
        elif ev["type"] in ("crate.add", "crate.remove"):
            cid, tid = ev["payload"]["crate_id"], ev["payload"]["track_id"]
            # For same (ms, counter), add wins over remove
            ms, cnt, _ = key_ord
            op_rank = 1 if ev["type"] == "crate.add" else 0
            eff = (ms, cnt, op_rank)
            cur = crate_ops.setdefault(cid, {})
            if tid not in cur or eff > cur[tid][0]:
                cur[tid] = (eff, ev["type"])
    out_tags = {tid: {f: v for f, (_, v) in flds.items()} for tid, flds in tags.items()}
    out_crates = {
        cid: sorted([tid for tid, (_, tp) in items.items() if tp == "crate.add"])
        for cid, items in crate_ops.items()
    }
    return out_tags, out_crates


def main():
    passed = 0
    failed = 0

    def check(label, cond, detail=""):
        nonlocal passed, failed
        if cond:
            passed += 1
            print(f"  [PASS] {label}")
        else:
            failed += 1
            print(f"  [FAIL] {label} :: {detail}")

    # 1. Load & verify all 4 schemas are valid JSON
    lib_schema = load_json(os.path.join(SCHEMAS_DIR, "library.schema.json"))
    dev_schema = load_json(os.path.join(SCHEMAS_DIR, "devices.schema.json"))
    env_schema = load_json(os.path.join(SCHEMAS_DIR, "event-envelope.schema.json"))
    ev_schemas = load_json(os.path.join(SCHEMAS_DIR, "events.schema.json"))
    check("Load 4 JSON Schemas", True)

    # 2. Valid fixtures
    valid = load_json(os.path.join(FIXTURES_DIR, "valid-events.json"))
    errs = validate_by_schema(valid["library"], lib_schema)
    check("Valid library.json", len(errs) == 0, str(errs))
    errs = validate_by_schema(valid["devices"], dev_schema)
    check("Valid devices.json", len(errs) == 0, str(errs))
    for ev in valid["events"]:
        e1 = validate_by_schema(ev, env_schema)
        e2 = validate_by_schema(ev["payload"], ev_schemas["$defs"][ev["type"]], ev_schemas)
        check(f"Valid event {ev['type']}", len(e1) == 0 and len(e2) == 0, str(e1 + e2))

    # 3. Invalid fixtures MUST fail
    inv = load_json(os.path.join(FIXTURES_DIR, "invalid-events.json"))
    for item in inv["invalid_libraries"]:
        errs = validate_by_schema(item["data"], lib_schema)
        check(f"Invalid library rejected ({item['case']})", len(errs) > 0, "unexpectedly passed")
    for item in inv["invalid_events"]:
        ev = item["data"]
        e1 = validate_by_schema(ev, env_schema)
        e2 = validate_by_schema(ev["payload"], ev_schemas["$defs"][ev["type"]], ev_schemas) if ev.get("type") in ev_schemas["$defs"] else []
        check(f"Invalid event rejected ({item['case']})", len(e1 + e2) > 0, "unexpectedly passed")

    # 4. Naming fixtures (S4)
    naming = load_json(os.path.join(FIXTURES_DIR, "naming-cases.json"))
    for c in naming["cases"]:
        inp = c["input"]
        res = format_filename_s4(inp["artist"], inp["title"], inp["mix"], inp["ext"], inp["audio_hash"], inp["existing"])
        if "expected" in c:
            check(f"Naming S4 ({c['name']})", res == c["expected"], f"got '{res}' != '{c['expected']}'")
        else:
            ok = len(res) <= c["expected_max_len"] and res.endswith(c["expected_suffix"])
            check(f"Naming S4 ({c['name']})", ok, f"len={len(res)}, res='{res}'")

    # 5. HLC fixtures (S9)
    hlc = load_json(os.path.join(FIXTURES_DIR, "hlc-cases.json"))
    for c in hlc["cases"]:
        if "expected_next_ts" in c:
            nxt, warn = hlc_receive(c["local_ms"], c["local_state"], c["remote_ts"])
            check(f"HLC S9 ({c['name']})", nxt == c["expected_next_ts"] and warn == c["expected_drift_warning"], f"got {nxt}, warn={warn}")
        else:
            winner = c["compare_a"] if parse_hlc(c["compare_a"]) > parse_hlc(c["compare_b"]) else c["compare_b"]
            check(f"HLC S9 ({c['name']})", winner == c["expected_winner"], f"got {winner}")

    # 6. Merge fixtures (S5)
    merge = load_json(os.path.join(FIXTURES_DIR, "merge-cases.json"))
    for c in merge["cases"]:
        t_out, c_out = reconcile_merge(c["events"])
        if "expected_tags" in c:
            check(f"Merge S5 ({c['name']})", t_out == c["expected_tags"], f"got {t_out}")
        if "expected_crates" in c:
            check(f"Merge S5 ({c['name']})", c_out == c["expected_crates"], f"got {c_out}")

    # 7. Payload-hash synthetic fixtures (AMD-009)
    ph_dir = os.path.join(FIXTURES_DIR, "payload-hash")
    ph_exp = load_json(os.path.join(ph_dir, "expected.json"))
    import sys
    sys.path.insert(0, os.path.abspath(os.path.join(SPEC_DIR, "..", "..", "hub")))
    from libcore_py.audio_hash import compute_audio_hash, UnsupportedAudioFormatError
    for fn, exp_h in ph_exp["files"].items():
        got = compute_audio_hash(os.path.join(ph_dir, fn))
        check(f"PayloadHash AMD-009 ({fn})", got == exp_h and got.startswith("p1:"), f"got {got} != {exp_h}")
    for a, b in ph_exp["same_hash_pairs"]:
        check(f"PayloadHash tag/cover invariant ({a} == {b})", ph_exp["files"][a] == ph_exp["files"][b])
    for a, b in ph_exp["different_hash_pairs"]:
        check(f"PayloadHash diff audio ({a} != {b})", ph_exp["files"][a] != ph_exp["files"][b])
    for ufn in ph_exp["unsupported_files"]:
        raised = False
        try:
            compute_audio_hash(os.path.join(ph_dir, ufn))
        except UnsupportedAudioFormatError:
            raised = True
        check(f"PayloadHash unsupported rejected ({ufn})", raised, "did not raise UnsupportedAudioFormatError")

    # 8. Comment MyTag idempotency fixtures (S8 / AMD-021)
    from libcore_py.exporters.vdj import format_mytag_comment
    cmt_cases = load_json(os.path.join(FIXTURES_DIR, "comment-mytag-cases.json"))
    for c in cmt_cases["cases"]:
        inp = c["input"]
        got1 = format_mytag_comment(
            inp["existing_comment"],
            energy=inp.get("energy"),
            vocal=inp.get("vocal"),
            status=inp.get("status"),
        )
        got2 = format_mytag_comment(
            got1,
            energy=inp.get("energy"),
            vocal=inp.get("vocal"),
            status=inp.get("status"),
        )
        check(
            f"Comment MyTag S8 ({c['name']})",
            got1 == c["expected"] and got2 == c["expected"],
            f"got1='{got1}', got2='{got2}', expected='{c['expected']}'",
        )

    print(f"\nSUMMARY: {passed}/{passed + failed} PASS, {failed} FAIL")
    if failed > 0:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
