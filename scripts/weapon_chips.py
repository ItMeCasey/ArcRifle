"""The parts each chip adds to the pistol, SMG, bow and sword, in the same language as the rifle's in rifle_models.py: shapes step
up at levels 3 and 5 (at 2 and 3 for the chips that stop at level 3) and small white lights give the exact level."""
import math

from detail_models import box, pair, pips
from weapon_models import tube, post, turned


def step(tier):
    return 1 if tier < 3 else 2 if tier < 5 else 3


def vpips(count, x, y, z):
    """One small light per tier, in a column, on both faces of a part that faces z. z is the near face's outer side."""
    out = []
    for i in range(count):
        out += pair(box([x, y + i * 0.36, z], [x + 0.22, y + i * 0.36 + 0.22, z + 0.14], "white", True), axis=2)
    return out


def both(element):
    """A box on the near face of a flat weapon and the same on the far face."""
    return pair(element, axis=2)


def needle(e, tier, z, glow):
    """Pierce: a white-hot needle out of the emitter, longer and with more collars as it levels."""
    level = step(tier)
    length = [2.0, 3.6, 5.0][level - 1]
    e.append(box([7.82, 10.22, z - length], [8.18, 10.58, z + 1.0], "white", True))
    if level > 1:
        e += tube(10.4, z - 1.1, z - 0.5, 0.55, glow, True)
    if level > 2:
        e += tube(10.4, z - 2.9, z - 2.3, 0.48, glow, True)


def scope(e, tier, front, z0, z1, rail, glow):
    """Range: a bead on the front sight, then a scope on the top rail."""
    level = step(tier)
    e += [box([7.7, 13.4, front + 0.3], [8.3, 14.5, front + 0.75], "trim"), box([7.78, 14.5, front + 0.32], [8.22, 15.0, front + 0.73], "amber", True)]
    if level > 1:
        y = rail + 1.55
        e += [box([7.45, rail - 0.1, z0 + 0.5], [8.55, y - 0.6, z0 + 1.3], "trim"), box([7.45, rail - 0.1, z1 - 1.3], [8.55, y - 0.6, z1 - 0.5], "trim")]
        e += tube(y, z0, z1, 0.85, "dark")
        e += tube(y, z0 - 1.6, z0, 1.1, "brass")
        e += tube(y, z1, z1 + 0.8, 1.0, "trim")
        e.append(box([7.4, y - 0.6, z0 - 1.72], [8.6, y + 0.6, z0 - 1.6], "amber", True))
        e.append(box([7.5, y - 0.5, z1 + 0.8], [8.5, y + 0.5, z1 + 0.92], glow, True))


def prongs(e, front, glow):
    """The top level of Range: the emitter's jaws reach further out."""
    e += [box([6.7, 11.5, front - 2.8], [9.3, 12.45, front + 0.1], "steel"), box([6.7, 8.35, front - 2.8], [9.3, 9.3, front + 0.1], "steel")]
    e += [box([7.0, 11.25, front - 2.5], [9.0, 11.5, front - 0.6], glow, True), box([7.0, 9.3, front - 2.5], [9.0, 9.55, front - 0.6], glow, True)]


def reflex(e, z, glow):
    """Targeting: a reflex sight, green glass in a frame with a red dot over it."""
    e.append(box([7.0, 12.4, z], [9.0, 13.0, z + 2.0], "trim"))
    e += pair(box([7.0, 13.0, z + 0.2], [7.35, 14.9, z + 0.75], "brass"))
    e.append(box([7.0, 14.9, z + 0.2], [9.0, 15.3, z + 0.75], "brass"))
    e.append(box([7.35, 13.0, z + 0.33], [8.65, 14.9, z + 0.6], "green", True))
    e.append(box([7.75, 15.3, z + 0.3], [8.25, 15.75, z + 0.7], "crimson", True))


def side_vials(e, tier, z0, z1, x):
    """Life Draw: red vials lying along both flanks, one per level."""
    for i in range(tier):
        y = 8.75 + i * 1.2
        e += pair(box([x - 0.95, y, z0 + 0.35], [x - 0.05, y + 0.9, z1 - 0.35], "crimson", True))
        for a, b in ((z0, z0 + 0.35), (z1 - 0.35, z1)):
            e += pair(box([x - 1.05, y - 0.08, a], [x + 0.15, y + 0.98, b], "dark"))


def coils_on_top(e, tier, z0, gap):
    """Static Stun: pairs of tesla posts with frost caps along the top of the windings."""
    for i in range(step(tier)):
        z = z0 + i * gap
        e += pair(box([6.35, 11.9, z], [6.95, 13.2, z + 0.55], "trim"))
        e += pair(box([6.15, 13.2, z - 0.15], [7.15, 14.1, z + 0.7], "frost", True))


def funnel(e, z, top):
    """Collector: a gold intake under the front, lit from inside."""
    e += [box([6.4, top - 0.7, z], [9.6, top + 0.15, z + 2.4], "gold"), box([6.85, top - 1.4, z + 0.35], [9.15, top - 0.7, z + 2.05], "dark"),
          box([7.3, top - 2.0, z + 0.65], [8.7, top - 1.4, z + 1.75], "gold"), box([6.75, top - 1.25, z + 0.7], [9.25, top - 0.85, z + 1.7], "amber", True),
          box([7.45, top - 2.1, z + 0.8], [8.55, top - 2.0, z + 1.6], "amber", True)]


def pistol(name, tier):
    e, level, g = [], step(tier), "plasma_cyan"
    if name == "capacity":
        h = [2.0, 3.3, 4.6][level - 1]
        e += [box([6.75, -1.8 - h, 14.1], [9.25, -2.45, 18.0], "gun"),
              box([6.55, -2.5 - h, 13.8], [9.45, -1.8 - h, 18.3], "brass"),
              box([6.6, -1.5 - h, 14.9], [9.4, -2.9, 17.2], g, True)]
        turned(e, -18, (8, 8.2, 16.0))
        e += pips(tier, 6.07, 8.1, 15.5)
    elif name == "efficiency":
        for i in range(level + 1):
            z = 5.9 + i * 1.15
            e += pair(box([5.55, 5.35, z], [6.35, 7.4, z + 0.45], "frost", True))
        e += pips(tier, 6.17, 7.42, 3.2)
    elif name == "range":
        scope(e, tier, 2.1, 3.6, 9.4, 13.8, g)
        if level > 2:
            prongs(e, -3, g)
        e += pips(tier, 6.27, 8.5, -1.9)
    elif name == "targeting":
        reflex(e, 13.75, g)
    elif name == "ricochet":
        # bounce plates standing off the emitter at an angle, one pair per level
        for i in range(tier):
            z = -2.7 + i * 1.65
            e += pair(box([5.6, 11.5, z + 0.45], [6.45, 12.1, z + 0.95], "steel"))
            plate = [box([5.15, 10.3, z], [5.65, 12.7, z + 1.4], "brass"), box([5.02, 10.6, z + 0.2], [5.15, 12.4, z + 1.2], g, True)]
            e += turned(plate, -22, (5.4, 10.4, z + 0.7), "y")
            other = [box([10.35, 10.3, z], [10.85, 12.7, z + 1.4], "brass"), box([10.85, 10.6, z + 0.2], [10.98, 12.4, z + 1.2], g, True)]
            e += turned(other, 22, (10.6, 10.4, z + 0.7), "y")
    elif name == "pierce":
        needle(e, tier, -3, g)
    elif name == "static_stun":
        coils_on_top(e, tier, 8.95, 1.25)
        e += pips(tier, 6.07, 10.95, 13.75)
    elif name == "looting":
        for i in range(tier):
            x = 6.45 + i * 1.07
            e.append(box([x, 8.4, 18.9], [x + 0.9, 9.5, 19.6], "gold", True))
    elif name == "collector":
        funnel(e, 5.0, 4.75)
    elif name == "life_draw":
        side_vials(e, tier, 8.7, 12.3, 6.1)
    return e


def smg(name, tier):
    e, level, g = [], step(tier), "plasma_green"
    if name == "capacity":
        h = [2.2, 3.6, 5.0][level - 1]
        e += [box([6.65, -3.7 - h, 3.75], [9.35, -3.6, 7.05], "gun"),
              box([6.45, -4.4 - h, 3.4], [9.55, -3.7 - h, 7.4], "brass"),
              box([6.5, -3.3 - h, 4.55], [9.5, -4.2, 6.25], g, True)]
        turned(e, 22, (8, -3.2, 5.4))
        e += pips(tier, 6.07, 8.1, 14.3)
    elif name == "efficiency":
        for i in range(level + 1):
            z = -5.2 + i * 1.5
            e += pair(box([5.25, 8.95, z], [5.95, 11.85, z + 0.45], "frost", True))
        e += pips(tier, 5.67, 11.95, -1.3)
    elif name == "range":
        scope(e, tier, 1.2, 4.0, 10.4, 13.8, g)
        if level > 2:
            prongs(e, -11, g)
        e += pips(tier, 6.27, 8.45, -10.0)
    elif name == "targeting":
        reflex(e, 13.0, g)
    elif name == "overdrive":
        # exhaust stacks along the top of the shroud, raked back, with hot mouths
        for i in range(level + 1):
            z = -4.9 + i * 1.5
            stack = [box([7.3, 12.1, z], [8.7, 14.6, z + 0.9], "copper"), box([7.2, 14.6, z - 0.1], [8.8, 15.3, z + 1.0], "ember", True)]
            e += turned(stack, 22.5, (8, 12.4, z + 0.45))
        e += pair(box([6.9, 12.0, -5.3], [7.35, 13.0, 0.6], "brass"))
        e += pips(tier, 5.67, 8.95, -3.6)
    elif name == "pierce":
        needle(e, tier, -11, g)
    elif name == "static_stun":
        coils_on_top(e, tier, 7.95, 1.3)
        e += pips(tier, 6.07, 10.97, 13.0)
    elif name == "looting":
        for i in range(tier):
            x = 6.75 + i * 0.85
            e.append(box([x, 12.45, 28.75], [x + 0.75, 13.45, 29.65], "gold", True))
    elif name == "collector":
        funnel(e, -2.0, 4.65)
    elif name == "life_draw":
        side_vials(e, tier, 7.7, 11.5, 6.1)
    return e


def limb_sections(sign):
    """Where the bow's limb sections lie, walked the same way weapon_models.bow() builds them: (pivot y, pivot z, length, lean)."""
    y, z = (15.0 if sign > 0 else 1.0), 4.6
    out = []
    for length, lean in ((2.6, 6), (2.3, 14), (2.3, 24), (2.2, 34), (2.3, 46), (2.2, 57)):
        out.append((y, z, length, lean))
        y += sign * length * math.cos(math.radians(lean)) * 0.96
        z += length * math.sin(math.radians(lean)) * 0.96
    return out


def bow(name, tier):
    e, level, g = [], step(tier), "plasma_violet"
    if name == "capacity":
        # cells clipped to both sides of the front bar, clear of where the arrow lies
        for i in range(level):
            y = [1.3, 3.55, 5.8][i]
            e += pair(box([5.9, y, 1.2], [7.5, y + 1.95, 3.3], "gun"))
            e += pair(box([5.75, y + 0.35, 1.55], [5.9, y + 1.6, 2.95], g, True))
            e += pair(box([6.15, y + 0.35, 1.05], [7.15, y + 1.6, 1.2], g, True))
            e += pair(box([6.15, y + 0.35, 3.3], [7.15, y + 1.6, 3.45], g, True))
        for i in range(tier):
            # on the outer face of the lowest cell, under its window
            e += pair(box([5.76, 1.36, 1.3 + i * 0.36], [5.9, 1.58, 1.52 + i * 0.36], "white", True))
    elif name == "efficiency":
        for i in range(level + 1):
            y = 9.75 + i * 1.08
            e += pair(box([5.55, y, 2.9], [6.4, y + 0.42, 5.1], "frost", True))
        for i in range(tier):
            e += pair(box([6.16, 14.12, 2.95 + i * 0.36], [6.3, 14.34, 3.17 + i * 0.36], "white", True))
    elif name == "range":
        # a sight arm off the top of the riser, one glowing pin per step
        reach = [2.6, 4.2, 5.8][level - 1]
        e.append(box([7.55, 15.6, 2.5 - reach], [8.45, 16.3, 2.5], "brass"))
        for i in range(level):
            z = 2.9 - reach + i * 1.5
            e += [box([7.75, 16.3, z], [8.25, 17.7, z + 0.45], "trim"), box([7.55, 17.7, z - 0.15], [8.45, 18.55, z + 0.6], "amber", True)]
        for i in range(tier):
            e += pair(box([7.42, 15.82, 0.55 + i * 0.36], [7.55, 16.04, 0.77 + i * 0.36], "white", True))
    elif name == "targeting":
        e += [box([7.0, 17.1, 1.9], [9.0, 19.4, 3.4], "trim"), box([7.35, 17.6, 3.4], [8.65, 18.9, 3.6], "crimson", True),
              box([7.35, 17.6, 1.7], [8.65, 18.9, 1.9], "green", True)]
        e += pair(box([6.8, 17.7, 2.2], [7.0, 18.8, 3.1], "green", True))
    elif name == "multishot":
        # a fan of plasma bolts racked on the back of the riser, one per level
        angles = {1: (0,), 2: (-22.5, 22.5), 3: (-45, 0, 45)}[tier]
        e.append(box([6.7, 9.9, 9.5], [9.3, 11.5, 10.3], "trim"))
        for a in angles:
            bolt = [box([7.6, 11.0, 9.75], [8.4, 14.2, 10.55], g, True), box([7.75, 14.2, 9.9], [8.25, 15.2, 10.4], "white", True),
                    box([7.35, 11.6, 9.6], [8.65, 12.2, 10.7], "brass")]
            e += turned(bolt, a, (8, 10.7, 10.1), "z") if a else bolt
    elif name == "static_stun":
        # frost collars on the limbs: the upper one first, then both, then a second on each
        spots = [(1, 3), (-1, 3), (1, 0), (-1, 0)][:{1: 1, 2: 2, 3: 4}[level]]
        for sign, index in spots:
            y, z, length, lean = limb_sections(sign)[index]
            mid = y + sign * length * 0.5
            collar = [box([5.75, mid - 0.55, z - 2.0], [10.25, mid + 0.55, z + 2.0], "frost", True)]
            e += turned(collar, sign * lean, (8, y, z))
        y, z, length, lean = limb_sections(1)[3]
        lights = []
        for i in range(tier):
            lights += pair(box([6.35, y + 0.1 + i * 0.4, z - 0.11], [6.5, y + 0.32 + i * 0.4, z + 0.11], "white", True))
        e += turned(lights, lean, (8, y, z))
    elif name == "looting":
        for i in range(tier):
            x = 6.5 + i * 1.02
            e.append(box([x, -0.15, 7.3], [x + 0.92, 1.05, 8.2], "gold", True))
    elif name == "collector":
        funnel(e, 4.3, 0.05)
    elif name == "life_draw":
        for i in range(tier):
            z = 2.95 + i * 1.15
            e += pair(box([4.95, 10.0, z + 0.05], [5.9, 13.5, z + 0.95], "crimson", True))
            e += pair(box([4.85, 9.4, z], [6.4, 10.0, z + 1.0], "dark"))
            e += pair(box([4.85, 13.5, z], [6.4, 14.1, z + 1.0], "dark"))
    return e


def sword(name, tier):
    e, level, g = [], step(tier), "plasma_red"
    if name == "capacity":
        # cells stacked up the outside of both guard towers
        for i in range(level):
            y = 1.6 + i * 2.05
            e += pair(box([0.9, y, 6.7], [2.75, y + 1.8, 9.3], "gun"))
            for x in (1.25, 13.6):
                e += both(box([x, y + 0.3, 6.55], [x + 1.15, y + 1.5, 6.7], g, True))
            e += pair(box([0.75, y + 0.3, 7.2], [0.9, y + 1.5, 8.8], g, True))
        e += vpips(tier, 4.55, 2.6, 6.37)
    elif name == "efficiency":
        for i in range(level + 1):
            x = 2.35 + i * 0.95
            e.append(box([x, -3.9, 6.75], [x + 0.45, -1.35, 9.25], "frost", True))
        e += vpips(tier, 2.35, -1.18, 6.48)
    elif name == "targeting":
        e += both(box([6.9, 6.5, 5.75], [9.1, 8.7, 6.35], "trim"))
        e += both(box([7.25, 6.85, 5.6], [8.75, 8.35, 5.75], "green", True))
        e += both(box([7.7, 7.3, 5.45], [8.3, 7.9, 5.6], "crimson", True))
    elif name == "chain_arc":
        # clamps up both edges of the blade, each throwing a spark outward
        for i in range(level):
            y = 14.2 + i * 4.4
            e += pair(box([4.9, y, 6.95], [6.3, y + 1.1, 9.05], "brass"))
            left = [box([2.9, y + 0.3, 7.65], [4.95, y + 0.8, 8.35], "amber", True)]
            right = [box([11.05, y + 0.3, 7.65], [13.1, y + 0.8, 8.35], "amber", True)]
            e += turned(left, -22.5, (4.95, y + 0.55, 8), "z") + turned(right, 22.5, (11.05, y + 0.55, 8), "z")
        e += vpips(tier, 11.0, 2.6, 6.37)
    elif name == "parry":
        # knuckle bars turned down off both ends of the guard, reaching the pommel at the top level
        low = [-4.6, -7.9, -11.3][tier - 1]
        e += pair(box([0.7, low, 7.1], [1.9, -1.0, 8.9], "steel"))
        e += both(box([1.0, low + 0.5, 6.95], [1.6, -1.6, 7.1], g, True))
        e += [box([14.4, low + 0.5, 6.95], [15.0, -1.6, 7.1], g, True), box([14.4, low + 0.5, 8.9], [15.0, -1.6, 9.05], g, True)]
        e += pair(box([0.5, low - 0.6, 6.9], [2.1, low + 0.3, 9.1], "brass"))
        if tier == 3:
            e += pair(box([2.1, -11.75, 7.3], [6.3, -10.75, 8.7], "brass"))
    elif name == "static_stun":
        # frost collars around the foot of the blade
        for i in range(level):
            y = 8.35 + i * 1.85
            e.append(box([5.55, y, 6.75], [10.45, y + 0.8, 9.25], "frost", True))
        e += vpips(tier, 7.27, -0.95, 6.16)
    elif name == "looting":
        for i in range(tier):
            x = 6.55 + i * 1.02
            e += both(box([x, -2.55, 5.75], [x + 0.88, -1.6, 6.7], "gold", True))
    elif name == "collector":
        e += post(-11.45, -10.35, 2.35, "gold") + post(-11.15, -10.65, 2.5, "amber", True)
    elif name == "life_draw":
        for i in range(tier):
            x = 10.0 + i * 1.3
            e.append(box([x, -4.6, 7.0], [x + 1.05, -2.0, 9.0], "crimson", True))
            e.append(box([x - 0.08, -2.0, 6.85], [x + 1.13, -1.35, 9.15], "dark"))
            e.append(box([x - 0.08, -5.2, 6.85], [x + 1.13, -4.6, 9.15], "dark"))
    return e


PARTS = {"pistol": pistol, "smg": smg, "bow": bow, "sword": sword}
