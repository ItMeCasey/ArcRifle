"""Models for the pistol, SMG, bow and sword, built the way Arc Driller's drill is: octagons for anything round, element rotation
for anything angled, and glowing sections as a lit core behind glass in a metal cage. Guns lie along z, muzzle toward -z."""
from detail_models import box, pair, MATERIALS

MATERIALS.setdefault("brass", ((206, 160, 62), 8, "bevel", True))
MATERIALS.setdefault("plasma_cyan", ((64, 216, 255), 8, "soft", False))
MATERIALS.setdefault("plasma_green", ((84, 255, 112), 8, "soft", False))
MATERIALS.setdefault("plasma_violet", ((176, 86, 255), 8, "soft", False))
MATERIALS.setdefault("plasma_red", ((255, 56, 68), 10, "soft", False))


def tube(y, z0, z1, r, mat, glows=False, x=8.0):
    """An octagonal section around an axis along z, at height y."""
    cut = r * 0.3
    return [box([x - r, y - r + cut, z0], [x + r, y + r - cut, z1], mat, glows),
            box([x - r + cut, y - r, z0 + 0.02], [x + r - cut, y + r, z1 - 0.02], mat, glows)]


def post(y0, y1, r, mat, glows=False, z=8.0):
    """The same around an axis along y."""
    cut = r * 0.3
    return [box([8 - r, y0, z - r + cut], [8 + r, y1, z + r - cut], mat, glows),
            box([8 - r + cut, y0 + 0.02, z - r], [8 + r - cut, y1 - 0.02, z + r], mat, glows)]


def turned(parts, angle, origin, axis="x"):
    for p in parts:
        p["rotate"] = {"origin": list(origin), "axis": axis, "angle": angle}
    return parts


def coil(e, y, z0, z1, r, glow, n):
    """Glowing rings on a dark core, seen through glass and caged by brass rails."""
    e += tube(y, z0, z1, r * 0.55, "black")
    step = (z1 - z0) / n
    for i in range(n):
        e += tube(y, z0 + i * step + step * 0.2, z0 + i * step + step * 0.75, r, glow, True)
    e += pair(box([8 - r - 0.3, y + r * 0.45, z0], [8 - r + 0.15, y + r + 0.25, z1], "brass"))
    e += pair(box([8 - r - 0.3, y - r - 0.25, z0], [8 - r + 0.15, y - r * 0.45, z1], "brass"))
    e.append(box([8 - r + 0.15, y + r, z0], [8 + r - 0.15, y + r + 0.3, z1], "brass"))
    e += pair(box([8 - r - 0.18, y - r * 0.45, z0], [8 - r - 0.08, y + r * 0.45, z1], "glass"))


def windings(e, y, z0, z1, r, n):
    e += tube(y, z0, z1, r * 0.8, "dark")
    step = (z1 - z0) / n
    for i in range(n):
        e += tube(y, z0 + i * step + step * 0.15, z0 + i * step + step * 0.8, r, "copper")


def emitter(e, y, z0, z1, glow):
    e += [box([6.4, y + 1.0, z0], [9.6, y + 2.3, z1], "gunlight"), box([6.4, y - 2.3, z0], [9.6, y - 1.0, z1], "gunlight")]
    e += [box([6.7, y + 0.5, z0], [9.3, y + 1.0, z0 + 1.1], "steel"), box([6.7, y - 1.0, z0], [9.3, y - 0.5, z0 + 1.1], "steel")]
    e += tube(y, z0 + 0.9, z1, 0.7, glow, True)
    e += tube(y, z1 - 1.3, z1, 1.25, "steel")


def raked_grip(e, z, top, length, glow=None):
    pivot = (8, top, z + 2)
    g = [box([6.7, top - length, z], [9.3, top, z + 4], "gun"), box([6.4, top - length - 0.8, z - 0.3], [9.6, top - length, z + 4.4], "trim")]
    if glow:
        g += [box([6.45, top - length + 1.2, z + 1.0], [9.55, top - 1.8, z + 3.0], glow, True),
              box([6.3, top - length + 0.8, z + 0.6], [9.7, top - length + 1.3, z + 3.4], "brass"),
              box([6.3, top - 1.9, z + 0.6], [9.7, top - 1.4, z + 3.4], "brass"),
              box([6.3, top - length / 2 - 0.25, z + 0.8], [9.7, top - length / 2 + 0.25, z + 3.2], "brass")]
    else:
        g += pair(box([6.5, top - length + 1.0, z + 0.8], [6.7, top - 1.6, z + 3.2], "grip"))
    e += turned(g, -18, pivot)


def pistol():
    g, y = "plasma_cyan", 10.4
    e = []
    emitter(e, y, -3, 2, g)
    e += tube(y, 2, 3.2, 2.55, "brass")
    coil(e, y, 3.2, 8.6, 2.0, g, 6)
    windings(e, y, 8.6, 12.4, 1.95, 4)
    e += tube(y, 12.4, 13.6, 2.55, "brass")
    e.append(box([6.2, 7.8, 13.6], [9.8, 12.6, 19], "gun"))
    e += turned([box([6.6, 10.6, 18.3], [9.4, 12.9, 20.0], "trim")], -30, (8, 11.6, 19))
    e += pair(box([6.05, 10.5, 14.4], [6.2, 10.9, 18.4], g, True))
    e += turned([box([6.03, 9.0, 13.6], [6.2, 9.4, 15.8], g, True), box([9.8, 9.0, 13.6], [9.97, 9.4, 15.8], g, True)], -35, (8, 9.2, 14.6))
    e += [box([7.4, 12.6, 16.2], [8.6, 13.6, 17.8], "trim"), box([7.4, 12.7, 2.1], [8.6, 13.6, 3.1], "trim")]
    e += tube(7.9, 3.4, 12.4, 0.5, "copper", x=6.4) + tube(7.9, 3.4, 12.4, 0.5, "copper", x=9.6)
    e.append(box([6.3, 5.2, 2.4], [9.7, 7.6, 10.6], "dark"))
    for i in range(5):
        e.append(box([6.1, 4.7, 3.0 + i * 1.5], [9.9, 5.4, 4.0 + i * 1.5], "gun"))
    e.append(box([6.15, 6.2, 3.0], [6.3, 6.6, 5.4], g, True))
    e += [box([7.5, 3.3, 10.6], [8.5, 3.8, 14.8], "gun"), box([7.5, 3.8, 10.6], [8.5, 7.6, 11.1], "gun")]
    e += turned([box([7.7, 4.8, 12.3], [8.3, 7.8, 12.8], "copper")], -15, (8, 7.6, 12.5))
    raked_grip(e, 14.0, 8.2, 10.0, g)
    return e


def smg():
    g, y = "plasma_green", 10.4
    e = []
    emitter(e, y, -11, -7, g)
    e += tube(y, -7, -5.8, 2.55, "brass")
    e += tube(y, -5.8, 1, 2.2, "vent")
    e += tube(y, 1, 2.2, 2.55, "brass")
    coil(e, y, 2.2, 7.6, 2.0, g, 6)
    windings(e, y, 7.6, 11.6, 1.95, 4)
    e += tube(y, 11.6, 12.8, 2.55, "brass")
    e.append(box([6.2, 7.8, 12.8], [9.8, 12.6, 19], "gun"))
    e += pair(box([6.05, 10.5, 13.6], [6.2, 10.9, 18.6], g, True))
    e += [box([7.4, 12.6, 15.8], [8.6, 13.6, 17.4], "trim"), box([7.4, 12.7, 1.2], [8.6, 13.6, 2.2], "trim")]
    e += tube(7.9, -1, 11.6, 0.5, "copper", x=6.4) + tube(7.9, -1, 11.6, 0.5, "copper", x=9.6)
    e.append(box([6.3, 5.1, -3.5], [9.7, 7.6, 5.5], "dark"))
    for i in range(6):
        e.append(box([6.1, 4.6, -3.0 + i * 1.45], [9.9, 5.3, -2.0 + i * 1.45], "gun"))
    e.append(box([6.15, 6.1, -2.4], [6.3, 6.5, 0.2], g, True))
    # the curved magazine: three sections, each leaning a little further forward
    top, z = 7.6, 6.2
    for k, angle in enumerate((8, 15, 22)):
        y1 = top - k * 3.5
        zk = z - k * 0.75
        sec = [box([6.6, y1 - 3.7, zk], [9.4, y1, zk + 3.2], "gun"), box([6.42, y1 - 3.2, zk + 0.95], [9.58, y1 - 0.4, zk + 2.25], g, True)]
        e += turned(sec, angle, (8, y1, zk + 1.6))
    e += turned([box([6.3, -3.8, 3.4], [9.7, -2.9, 7.4], "trim")], 22, (8, -3.2, 5.4))
    e += [box([7.5, 3.5, 10.2], [8.5, 4.0, 14.4], "gun")]
    e += turned([box([7.7, 4.8, 12.0], [8.3, 7.8, 12.5], "copper")], -15, (8, 7.6, 12.2))
    raked_grip(e, 14.0, 8.2, 9.4)
    e += [box([6.6, 10.4, 19], [9.4, 12.2, 20.4], "copper"), box([7.2, 10.7, 20.4], [8.8, 11.9, 28.6], "gun"), box([7.2, 6.3, 25.4], [8.8, 7.5, 28.6], "gun")]
    e += turned([box([7.2, 8.0, 20.2], [8.8, 9.2, 27.4], "gun")], 28, (8, 8.6, 23.8))
    e += [box([6.9, 5.7, 28.6], [9.1, 12.6, 29.8], "bronze"), box([6.8, 5.9, 29.8], [9.2, 12.4, 30.6], "grip")]
    return e


def bow():
    g, mid = "plasma_violet", 8.0
    e = []
    e.append(box([6.3, 8.6, 3.0], [9.7, 15.0, 6.6], "gun"))
    e.append(box([6.0, 9.4, 5.2], [10.0, 14.0, 9.6], "brass"))
    e.append(box([5.75, 10.2, 6.0], [10.25, 13.2, 8.8], g, True))
    e += [box([5.6, 10.0, 5.8], [5.75, 13.4, 9.0], "glass"), box([10.25, 10.0, 5.8], [10.4, 13.4, 9.0], "glass")]
    e += post(0.8, 8.6, 1.25, "grip", z=5.5)
    e += [box([6.5, 0.0, 3.6], [9.5, 0.9, 7.4], "trim"), box([7.4, 0.9, 1.8], [8.6, 8.6, 2.6], "gun"), box([7.6, 6.4, 2.6], [8.4, 8.4, 4.3], "copper")]

    def limb(sign):
        out = []
        y, z = (15.0, 4.6) if sign > 0 else (1.0, 4.6)
        # each section leans further back than the last, which is what makes the curve
        import math
        plan = [(2.6, 6, 3.4, "brass"), (2.3, 14, 2.4, "coil"), (2.3, 24, 2.4, "coil"), (2.2, 34, 3.0, "brass"), (2.3, 46, 2.2, "gun"), (2.2, 57, 2.2, "gun")]
        for length, lean, thick, kind in plan:
            a = sign * lean
            lo, hi = (y, y + length) if sign > 0 else (y - length, y)
            piv = (8, y, z)
            if kind == "coil":
                sec = [box([7.2, lo, z - 0.8], [8.8, hi, z + 0.8], "black")]
                for i in range(2):
                    c = lo + length * (0.14 + i * 0.46)
                    sec.append(box([6.5, c, z - thick / 2 - 0.35], [9.5, c + length * 0.3, z + thick / 2 + 0.35], g, True))
                sec.append(box([6.9, lo, z + thick / 2 - 0.1], [9.1, hi, z + thick / 2 + 0.25], "copper"))
            else:
                w = 1.5 if kind == "brass" else 1.1
                sec = [box([8 - w, lo, z - thick / 2], [8 + w, hi, z + thick / 2], kind)]
                if kind == "gun":
                    sec.append(box([7.4, lo + 0.3, z - thick / 2 - 0.45], [8.6, hi - 0.3, z - thick / 2], "copper"))
            out.extend(turned(sec, a, piv))
            y += sign * length * math.cos(math.radians(lean)) * 0.96
            z += length * math.sin(math.radians(lean)) * 0.96
        # the claw at the tip: two jaws around a lit crystal
        out.append(box([6.6, y - 0.9, z - 0.6], [9.4, y + 0.9, z + 1.2], "brass"))
        for lean in (28, 88):
            lo, hi = (y, y + 3.4) if sign > 0 else (y - 3.4, y)
            out += turned([box([7.0, lo, z + 0.3], [9.0, hi, z + 1.5], "gunlight")], sign * lean, (8, y, z + 0.9))
        lo, hi = (y + 0.2, y + 1.8) if sign > 0 else (y - 1.8, y - 0.2)
        out += turned([box([7.3, lo, z + 0.5], [8.7, hi, z + 1.9], g, True)], sign * 58, (8, y, z + 1.0))
        return out, y, z

    upper, top_y, tip_z = limb(1)
    lower, bottom_y, _ = limb(-1)
    e += upper + lower
    e.append(box([7.7, bottom_y - 0.6, tip_z + 1.4], [8.3, top_y + 0.6, tip_z + 2.0], g, True))
    return e


def sword():
    g = "plasma_red"
    e = []
    e += post(-16.0, -15.0, 1.9, "trim") + post(-15.0, -11.8, 1.45, g, True) + post(-11.8, -10.6, 1.9, "brass")
    for x, z in ((6.0, 6.0), (9.4, 6.0), (6.0, 9.4), (9.4, 9.4)):
        e.append(box([x, -15.0, z], [x + 0.6, -11.8, z + 0.6], "gun"))
    for i in range(6):
        y = -10.6 + i * 1.35
        e += post(y, y + 1.35, 1.15 if i % 2 == 0 else 0.98, "grip")
    e += post(-2.5, -1.5, 1.6, "brass")
    e += [box([1.8, -1.5, 6.6], [14.2, 1.4, 9.4], "gun"), box([0.6, -1.2, 6.4], [2.0, 1.1, 9.6], "brass"), box([14.0, -1.2, 6.4], [15.4, 1.1, 9.6], "brass")]
    e += pair(box([2.8, -0.3, 6.45], [5.6, 0.3, 6.6], g, True)) + pair(box([2.8, -0.3, 9.4], [5.6, 0.3, 9.55], g, True))
    e += pair(box([2.9, 1.4, 6.5], [5.8, 7.6, 9.5], "gun"))
    e += turned([box([3.5, 7.2, 6.7], [5.7, 11.0, 9.3], "gunlight")], -12, (4.6, 7.4, 8), "z")
    e += turned([box([10.3, 7.2, 6.7], [12.5, 11.0, 9.3], "gunlight")], 12, (11.4, 7.4, 8), "z")
    e += pair(box([2.6, 2.4, 6.9], [2.9, 6.8, 9.1], "copper"))
    e += post(1.4, 6.8, 1.2, "black")
    for i in range(5):
        e += post(1.8 + i * 1.0, 2.45 + i * 1.0, 2.1, g, True)
    e += [box([5.6, 6.8, 6.3], [10.4, 7.9, 9.7], "brass"), box([5.6, 1.0, 6.3], [10.4, 1.8, 9.7], "brass")]
    # the blade: red plasma around a white-hot core, with lightning running up both faces
    e.append(box([6.1, 7.9, 7.45], [9.9, 28.6, 8.55], g, True))
    e.append(box([7.35, 7.9, 7.2], [8.65, 29.2, 8.8], "white", True))
    e.append(box([6.6, 28.6, 7.5], [9.4, 30.0, 8.5], g, True))
    e.append(box([7.1, 30.0, 7.55], [8.9, 31.2, 8.45], g, True))
    e.append(box([7.55, 31.2, 7.6], [8.45, 32.0, 8.4], g, True))
    for k, (y, x, a) in enumerate(((10.0, 5.6, 22), (13.4, 9.6, -28), (17.0, 5.5, 30), (20.6, 9.7, -20), (24.2, 5.7, 26))):
        for z0, z1 in ((7.05, 7.3), (8.7, 8.95)):
            e += turned([box([x, y, z0], [x + 0.75, y + 3.0, z1], "white", True)], a, (x + 0.4, y + 1.5, 8), "z")
    return e


WEAPONS = {"pistol": pistol, "smg": smg, "bow": bow, "sword": sword}


# ---- third pass: the small stuff (bolts, panel lines, vents, circuit traces, pipes)

def bolts(points, x=6.2, size=0.5):
    """Bolt heads standing proud of both sides of a body whose left face is at x. Points are (y, z)."""
    out = []
    for y, z in points:
        out += pair(box([x - 0.22, y - size / 2, z - size / 2], [x, y + size / 2, z + size / 2], "steel"))
    return out


def slots(y0, y1, zs, x=6.2, w=0.45):
    out = []
    for z in zs:
        out += pair(box([x - 0.12, y0, z], [x, y1, z + w], "black"))
    return out


def trace(path, glow, x=6.2):
    """A glowing circuit line over both sides: straight runs joined at 45 degrees. Points are (y, z)."""
    import math
    out = []
    for (y0, z0), (y1, z1) in zip(path, path[1:]):
        length = math.hypot(y1 - y0, z1 - z0)
        angle = -math.degrees(math.atan2(y1 - y0, z1 - z0))
        cy, cz = (y0 + y1) / 2, (z0 + z1) / 2
        seg = pair(box([x - 0.16, cy - 0.16, cz - length / 2], [x, cy + 0.16, cz + length / 2], glow, True))
        out += turned(seg, round(angle, 2), (8, cy, cz))
    return out


def detail_pistol():
    g = "plasma_cyan"
    e = bolts([(12.0, 14.2), (12.0, 18.3), (8.4, 18.3)])
    e += slots(11.2, 12.2, (15.4, 16.2, 17.0))
    e += trace([(9.6, 14.6), (9.6, 16.2), (10.9, 17.4)], g, 6.18)
    e += bolts([(12.3, 2.6), (8.6, 2.6), (12.3, 13.0), (8.6, 13.0)], 5.45, 0.55)
    e += bolts([(9.9, -2.3), (10.9, -2.3), (12.0, 0.8), (8.7, 0.8)], 6.4, 0.45)
    e += slots(11.7, 12.4, (-0.6, 0.0), 6.4, 0.3)
    e += bolts([(6.9, 3.0), (6.9, 9.9)], 6.3, 0.45)
    e += tube(6.6, 10.0, 13.8, 0.4, "copper", x=6.15) + tube(6.6, 10.0, 13.8, 0.4, "copper", x=9.85)
    e += [box([7.3, 13.55, 4.0], [8.7, 13.8, 7.6], "steel"), box([7.6, 13.8, 4.6], [8.4, 14.05, 5.0], "black"), box([7.6, 13.8, 6.0], [8.4, 14.05, 6.4], "black")]
    e += turned(bolts([(6.6, 14.9), (-0.2, 14.9), (6.6, 17.0), (-0.2, 17.0)], 6.7, 0.5), -18, (8, 8.2, 16.0))
    e += [box([6.6, 4.2, 2.0], [9.4, 4.7, 2.8], "brass"), box([6.6, 4.2, 10.0], [9.4, 4.7, 10.6], "brass")]
    return e


def detail_smg():
    g = "plasma_green"
    e = bolts([(12.0, 13.4), (12.0, 18.3), (8.4, 18.3), (8.4, 13.4)])
    e += slots(11.2, 12.2, (14.8, 15.6, 16.4))
    e += trace([(9.6, 13.8), (9.6, 15.8), (10.6, 16.8), (10.6, 18.4)], g, 6.18)
    e += bolts([(12.3, -6.4), (8.6, -6.4), (12.3, 1.6), (8.6, 1.6), (12.3, 12.2), (8.6, 12.2)], 5.45, 0.55)
    e += slots(9.3, 9.9, (-5.0, -3.8, -2.6, -1.4, -0.2), 5.8, 0.75)
    e += slots(10.3, 10.9, (-4.4, -3.2, -2.0, -0.8), 5.8, 0.75)
    e += bolts([(9.6, -10.3), (11.2, -10.3), (9.6, -7.8), (11.2, -7.8)], 6.4, 0.45)
    e += bolts([(6.8, -2.9), (6.8, 4.8)], 6.3, 0.45)
    e += [box([7.3, 13.55, 3.0], [8.7, 13.8, 11.0], "steel")]
    for z in (3.8, 5.4, 7.0, 8.6, 10.0):
        e.append(box([7.6, 13.8, z], [8.4, 14.05, z + 0.5], "black"))
    e += pair(box([5.2, 11.2, 16.6], [6.2, 11.8, 17.8], "steel"))
    e += tube(5.6, 9.6, 13.8, 0.4, "copper", x=6.15) + tube(5.6, 9.6, 13.8, 0.4, "copper", x=9.85)
    e += bolts([(11.3, 21.4), (11.3, 27.6), (6.9, 27.6)], 7.2, 0.45)
    e += turned(bolts([(6.6, 14.9), (0.2, 14.9), (6.6, 17.0), (0.2, 17.0)], 6.7, 0.5), -18, (8, 8.2, 16.0))
    e += [box([6.6, 4.1, -3.9], [9.4, 4.6, -3.1], "brass"), box([6.6, 4.1, 4.9], [9.4, 4.6, 5.6], "brass")]
    return e


def detail_bow():
    g = "plasma_violet"
    e = bolts([(9.3, 3.7), (14.3, 3.7), (9.3, 5.6)], 6.3, 0.5)
    e += bolts([(10.0, 9.0), (13.5, 9.0)], 6.0, 0.55)
    e += trace([(9.2, 3.4), (11.0, 3.4), (12.0, 4.4), (14.4, 4.4)], g, 6.28)
    for y0, y1 in ((8.7, 9.4), (14.0, 14.8)):
        e += [box([5.9, y0, 4.8], [10.1, y1, 9.9], "brass")]
    e += post(2.0, 2.6, 1.5, "copper", z=5.5) + post(4.2, 4.8, 1.5, "copper", z=5.5) + post(6.4, 7.0, 1.5, "copper", z=5.5)
    e += [box([6.0, 8.6, 1.9], [6.6, 14.6, 2.7], "copper"), box([9.4, 8.6, 1.9], [10.0, 14.6, 2.7], "copper")]
    e += bolts([(0.45, 4.3), (0.45, 6.7)], 6.5, 0.45)
    e += [box([7.3, 15.0, 2.3], [8.7, 17.2, 2.9], "steel"), box([7.3, -1.2, 2.3], [8.7, 1.0, 2.9], "steel")]
    return e


def detail_sword():
    g = "plasma_red"
    e = []
    for z0, z1 in ((6.38, 6.6), (9.4, 9.62)):
        for x in (2.3, 6.2, 9.3, 13.2):
            e.append(box([x, -1.2, z0], [x + 0.55, -0.65, z1], "steel"))
            e.append(box([x, 0.55, z0], [x + 0.55, 1.1, z1], "steel"))
        for x0 in (3.4, 11.9):
            e.append(box([x0, 2.2, z0], [x0 + 0.7, 6.6, z1], g, True))
            for y in (1.7, 6.9):
                e.append(box([x0, y, z0], [x0 + 0.7, y + 0.5, z1], "steel"))
        for x in (6.2, 9.4):
            e.append(box([x, 1.8, z0 - 0.15], [x + 0.4, 6.8, z1 + 0.15], "brass"))
        e.append(box([7.2, -0.9, z0 - 0.1], [8.8, 0.7, z1 + 0.1], "brass"))
        e.append(box([7.55, -0.55, z0 - 0.25], [8.45, 0.35, z1 + 0.25], g, True))
    e += post(-9.3, -8.8, 1.35, "copper") + post(-6.6, -6.1, 1.35, "copper") + post(-3.9, -3.4, 1.35, "copper")
    e += post(-15.3, -14.7, 2.05, "brass") + post(-12.3, -11.7, 2.05, "brass")
    # finer forks off the lightning
    for y, x, a in ((11.8, 4.9, -38), (15.4, 10.2, 42), (19.0, 4.8, -44), (22.8, 10.3, 36), (26.4, 5.0, -34)):
        for z0, z1 in ((7.1, 7.32), (8.68, 8.9)):
            e += turned([box([x, y, z0], [x + 0.4, y + 1.9, z1], "white", True)], a, (x + 0.2, y + 0.95, 8), "z")
    return e


_base = dict(WEAPONS)
WEAPONS = {name: (lambda name=name: _base[name]() + globals()["detail_" + name]()) for name in _base}
