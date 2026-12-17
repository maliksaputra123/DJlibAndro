"""Generate tests/flx4_midi_map.json from Mixxx Pioneer-DDJ-FLX4.midi.xml.

Notes:
- Pioneer/AlphaTheta official PDF ("DDJ-FLX4 List of MIDI Messages") is blocked
  by Cloudflare HTTP 403 for automated downloads.
- All entries derived from Mixxx's Pioneer-DDJ-FLX4.midi.xml are explicitly
  tagged with `"source": "mixxx_secondary_only"` for full honesty.
"""

from __future__ import annotations

import json
import xml.etree.ElementTree as ET
from pathlib import Path


def main() -> None:
    repo = Path(__file__).resolve().parent.parent
    xml_path = repo / "research" / "raw" / "mixxx_flx4.midi.xml"
    out_path = repo / "tests" / "flx4_midi_map.json"

    tree = ET.parse(xml_path)
    root = tree.getroot()

    inputs = []
    for ctrl in root.findall(".//controls/control"):
        group = (ctrl.findtext("group") or "").strip()
        key = (ctrl.findtext("key") or "").strip()
        status = (ctrl.findtext("status") or "").strip()
        midino = (ctrl.findtext("midino") or "").strip()
        desc = (ctrl.findtext("description") or "").strip()
        opts_el = ctrl.find("options")
        opts = [child.tag for child in opts_el] if opts_el is not None else []

        status_int = int(status, 16) if status.lower().startswith("0x") else None
        channel = (status_int & 0x0F) + 1 if status_int is not None else None
        msg_type = (status_int & 0xF0) if status_int is not None else None

        inputs.append(
            {
                "group": group,
                "key": key,
                "description": desc,
                "status_hex": status,
                "msg_type_hex": f"0x{msg_type:02X}" if msg_type is not None else None,
                "channel": channel,
                "data1_hex": midino,
                "options": opts,
                "source": "mixxx_secondary_only",
            }
        )

    outputs = []
    for out in root.findall(".//outputs/output"):
        group = (out.findtext("group") or "").strip()
        key = (out.findtext("key") or "").strip()
        status = (out.findtext("status") or "").strip()
        midino = (out.findtext("midino") or "").strip()
        on_val = (out.findtext("on") or "").strip()
        off_val = (out.findtext("off") or "").strip()
        desc = (out.findtext("description") or "").strip()

        status_int = int(status, 16) if status.lower().startswith("0x") else None
        channel = (status_int & 0x0F) + 1 if status_int is not None else None

        outputs.append(
            {
                "group": group,
                "key": key,
                "description": desc,
                "status_hex": status,
                "channel": channel,
                "data1_hex": midino,
                "on_hex": on_val,
                "off_hex": off_val,
                "source": "mixxx_secondary_only",
            }
        )

    payload = {
        "controller": "Pioneer DDJ-FLX4",
        "vdj_device_id": "PIFLX4",
        "primary_pdf_status": "HTTP 403 Cloudflare on pioneerdj.com/alphatheta.com",
        "secondary_source": "https://raw.githubusercontent.com/mixxxdj/mixxx/main/res/controllers/Pioneer-DDJ-FLX4.midi.xml",
        "summary": {
            "total_inputs": len(inputs),
            "total_outputs_led": len(outputs),
        },
        "inputs": inputs,
        "outputs_led": outputs,
    }

    out_path.write_text(json.dumps(payload, indent=2), encoding="utf-8")
    print(f"Wrote {out_path} ({len(inputs)} inputs, {len(outputs)} LED outputs)")


if __name__ == "__main__":
    main()
