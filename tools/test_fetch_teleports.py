import unittest

import fetch_teleports as fte

RINGS = """==A==
{| class="wikitable"
! Code !! Location !! Area !! Notes
|- id="AIQ"
|{{Fairycode|AIQ}}
|{{Map|mapID=-1|title=Fairy ring (AIQ)|2996,3114|mtype=pin|height=200|width=200}}
|[[Asgarnia]]: [[Mudskipper Point]]
|[[Mogre]]s, [[Rimmington]].
|- id="AIR"
|{{Fairycode|AIR}}
|{{Map|mapID=-1|title=Fairy ring (AIR)|2700,3247|mtype=pin}}
|[[South of Witchaven]]
|Notes.
|- id="ZZZ"
|{{Fairycode|ZZZ}}
|No map here
|Nowhere
|Skip me.
|}
==B==
{| class="wikitable"
|- id="BIQ"
|{{Fairycode|BIQ}}
|{{Map|mapID=-1|title=Fairy ring (BIQ)|3251,3095|mtype=pin|height=200|width=200}}
|[[Kharidian Desert]] near the [[Kalphite Hive]].
|[[Kalphite Lair]].
|}
"""


class FairyRingTest(unittest.TestCase):
    def test_parses_every_table_and_skips_rows_without_a_map(self):
        rings = fte.parse_fairy_rings(RINGS)
        self.assertEqual([r["name"] for r in rings], ["Fairy ring AIQ", "Fairy ring AIR", "Fairy ring BIQ"])

    def test_ring_fields(self):
        r = fte.parse_fairy_rings(RINGS)[0]
        self.assertEqual((r["x"], r["y"], r["plane"]), (2996, 3114, 0))
        self.assertEqual(r["kind"], "fairy-ring")
        self.assertTrue(r["members"])
        self.assertIn("dramen", r["how"])


WRAPPED = """{| class="wikitable"
|- id="AKR"
|{{Fairycode|AKR}} 
|{{Map|mapID=-1|title=Fairy ring
(AKR)|1827,3538|mtype=pin|height=200|width=200}} 
|[[Great Kourend]]: [[Hosidius Vinery]]
|[[Hosidius Vinery]], [[Tithe Farm]] minigame.
|}
"""


class WrappedRowTest(unittest.TestCase):
    def test_map_template_split_over_two_lines_still_parses(self):
        rings = fte.parse_fairy_rings(WRAPPED)
        self.assertEqual([(r["name"], r["x"], r["y"]) for r in rings], [("Fairy ring AKR", 1827, 3538)])


class MergeTest(unittest.TestCase):
    def test_merge_sorts_by_name(self):
        curated = [{"name": "Zeta", "how": "h", "kind": "spell", "x": 1, "y": 2, "plane": 0, "members": False}]
        rings = [{"name": "Alpha", "how": "h", "kind": "fairy-ring", "x": 3, "y": 4, "plane": 0, "members": True}]
        self.assertEqual([r["name"] for r in fte.merge(curated, rings)], ["Alpha", "Zeta"])

    def test_validate_rejects_missing_key_and_bad_coordinate(self):
        good = {"name": "A", "how": "h", "kind": "spell", "x": 1, "y": 2, "plane": 0, "members": False}
        fte.validate([good])
        with self.assertRaises(ValueError):
            fte.validate([dict(good, x="1")])
        with self.assertRaises(ValueError):
            fte.validate([{k: v for k, v in good.items() if k != "how"}])

    def test_validate_rejects_unknown_kind(self):
        with self.assertRaises(ValueError):
            fte.validate([{"name": "A", "how": "h", "kind": "portal", "x": 1, "y": 2, "plane": 0, "members": False}])


if __name__ == "__main__":
    unittest.main()
