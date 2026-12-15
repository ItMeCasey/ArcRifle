"""The Arc Rifle model and the parts each chip adds to it, built with the painter in detail_models.py.

Axis along z with the emitter toward -z, centered on x = 8 and y = 8 so that pair() can mirror a part to the other side.
"""
from detail_models import box, octagon, pair, pips

# the highest level each chip has; the parts change at levels 1, 3 and 5 (looting and life draw at 1, 2 and 3)
AUGMENT_TIERS = {"capacity": 5, "efficiency": 5, "range": 5, "friend_filter": 1, "hostile_lock": 1, "chain_arc": 5,
                 "pierce": 5, "static_stun": 5, "looting": 3, "collector": 1, "life_draw": 3}


def tube(y, z0, z1, radius, material, glows=False):
    """A rounded collar like octagon(), around an axis at height y."""
    cut = radius * 0.3
    return [box([8 - radius, y - radius + cut, z0], [8 + radius, y + radius - cut, z1], material, glows),
            box([8 - radius + cut, y - radius, z0 + 0.02], [8 + radius - cut, y + radius, z1 - 0.02], material, glows)]


def rifle():
    e = []
    # emitter: two prongs with a glowing core between them, and a bright needle tip
    e += pair(box([6.65, 7.2, -6.0], [7.15, 8.8, -1.6], "steel"))
    e += pair(box([6.45, 7.0, -6.0], [6.65, 9.0, -5.4], "trim"))
    e += pair(box([6.9, 8.8, -4.4], [7.15, 9.2, -2.2], "gunlight"))
    e.append(box([7.55, 7.55, -5.6], [8.45, 8.45, -1.5], "amber", True))
    e.append(box([7.8, 7.8, -5.45], [8.2, 8.2, -1.7], "white", True))
    e += octagon(-1.6, -0.6, 1.7, "bronze")
    e += octagon(-1.25, -0.95, 1.78, "amber", True)
    # barrel shroud and the helix coil: black core, rings alternating amber and magenta
    e += octagon(-0.6, 0.6, 1.3, "gun")
    e.append(box([6.2, 6.2, 0.6], [9.8, 9.8, 5.4], "black"))
    for i in range(5):
        z = 0.8 + i * 0.9
        e += octagon(z, z + 0.5, 2.15, "amber" if i % 2 == 0 else "magenta", True)
    e += pair(box([5.6, 7.5, 0.4], [5.95, 8.5, 5.6], "trim"))
    e += octagon(5.4, 6.2, 2.3, "bronze")
    # handguard with side vents, a lower rail and a foregrip
    e += octagon(6.2, 11, 2.0, "gun")
    e += pair(box([5.9, 7.0, 6.6], [6.1, 9.0, 10.6], "vent"))
    e.append(box([6.7, 5.6, 6.4], [9.3, 6.0, 10.8], "dark"))
    for i in range(5):
        y = 3.2 + i * 0.48
        inset = 0.0 if i % 2 == 0 else 0.1
        e.append(box([7.3 + inset, y, 7.5 + inset], [8.7 - inset, y + 0.48, 8.9 - inset], "grip"))
    e.append(box([7.1, 2.8, 7.3], [8.9, 3.2, 9.1], "trim"))
    e.append(box([7.0, 5.2, 7.2], [9.0, 5.54, 9.2], "trim"))
    # receiver: body, top rail, side windows and a port
    e += octagon(10.8, 11.2, 2.4, "bronze")
    e.append(box([6.0, 5.8, 11.2], [10.0, 10.2, 18], "gun"))
    e.append(box([7.3, 10.2, 11.4], [8.7, 10.7, 17.8], "trim"))
    e.append(box([7.7, 10.7, 14.6], [8.3, 10.85, 17.0], "black"))
    e.append(box([5.9, 7.2, 11.6], [6.0, 8.8, 12.8], "amber", True))
    e.append(box([10.0, 7.2, 11.6], [10.1, 8.8, 12.8], "magenta", True))
    e.append(box([10.0, 8.4, 15.6], [10.1, 9.6, 17.4], "black"))
    e += pair(box([5.95, 6.0, 17.6], [6.0, 9.8, 17.95], "vent"))
    # scope: mounts, tube, objective bell with an amber lens, eyepiece
    e += [box([7.4, 10.65, 12.2], [8.6, 11.4, 13.0], "trim"), box([7.4, 10.65, 16.0], [8.6, 11.4, 16.8], "trim")]
    e += tube(12.0, 11.0, 19.4, 0.85, "dark")
    e += tube(12.0, 9.2, 11.0, 1.1, "gun")
    e.append(box([7.4, 11.4, 9.1], [8.6, 12.6, 9.2], "amber", True))
    e += tube(12.0, 19.4, 20.2, 0.95, "trim")
    e.append(box([7.5, 11.5, 20.2], [8.5, 12.5, 20.3], "magenta", True))
    e.append(box([7.6, 12.85, 13.6], [8.4, 13.25, 14.6], "trim"))
    # power cell under the front of the receiver: four posts, a glowing core, glass sides
    e.append(box([6.5, 3.8, 11.4], [9.5, 4.1, 13.6], "trim"))
    for x, z in ((6.5, 11.4), (9.2, 11.4), (6.5, 13.3), (9.2, 13.3)):
        e.append(box([x, 4.1, z], [x + 0.3, 5.8, z + 0.3], "steel"))
    e.append(box([6.9, 4.1, 11.7], [9.1, 5.8, 13.3], "magenta", True))
    e += pair(box([6.45, 4.2, 11.7], [6.5, 5.7, 13.3], "glass"))
    # pistol grip, raked back, with a trigger and guard
    e += [box([7.15, 4.0, 15.0], [8.85, 5.8, 16.4], "grip"), box([7.1, 2.8, 15.4], [8.9, 4.0, 16.8], "grip"),
          box([7.15, 1.6, 15.8], [8.85, 2.8, 17.2], "grip"), box([6.95, 1.2, 15.8], [9.05, 1.6, 17.4], "bronze")]
    e += [box([7.75, 4.6, 14.2], [8.25, 5.8, 14.55], "copper"), box([7.6, 4.2, 13.7], [8.4, 4.6, 15.0], "dark"),
          box([7.6, 4.6, 13.7], [8.4, 5.8, 14.05], "dark")]
    # skeleton stock: top bar, lower bar, rear strut, cheek rest, butt pad
    e += [box([7.3, 8.8, 18], [8.7, 9.8, 26.6], "gun"), box([7.3, 5.0, 18], [8.7, 5.8, 24.0], "gun"),
          box([7.3, 5.0, 24.0], [8.7, 8.8, 25.2], "gun"), box([7.5, 9.8, 19.0], [8.5, 10.4, 23.0], "grip")]
    e += [box([7.0, 4.6, 26.6], [9.0, 10.2, 27.5], "grip"), box([6.9, 4.5, 27.5], [9.1, 10.3, 28.0], "bronze")]
    return e


def augment(name, tier):
    """The parts for one chip at one level. Shapes step up at levels 3 and 5; small lights give the exact level."""
    level = 1 if tier < 3 else 2 if tier < 5 else 3
    e = []
    if name == "capacity":
        for i in range([1, 2, 3][level - 1]):
            z = 18.2 + i * 2.2
            e += [box([6.9, 3.4, z], [9.1, 5.0, z + 2.0], "gun"), box([7.2, 3.35, z + 0.3], [8.8, 3.4, z + 1.7], "amber", True),
                  box([6.85, 3.6, z + 0.3], [6.9, 4.8, z + 1.7], "amber", True), box([9.1, 3.6, z + 0.3], [9.15, 4.8, z + 1.7], "amber", True)]
        e += pips(tier, 5.86, 9.4, 11.4)
    elif name == "efficiency":
        for i in range(level + 1):
            e += pair(box([5.55, 7.0, 6.5 + i * 1.1], [5.9, 9.0, 6.85 + i * 1.1], "frost", True))
        e += pips(tier, 5.86, 9.0, 8.0) if tier < 3 else pips(tier, 5.86, 9.0, 7.4)
    elif name == "range":
        e += [box([7.7, 10.4, 2.6], [8.3, 11.1, 3.0], "trim"), box([7.85, 11.1, 2.7], [8.15, 11.6, 2.9], "amber", True)]
        if level > 1:
            e += [box([7.5, 10.7, 6.4], [8.5, 11.0, 11.0], "trim"), box([7.5, 11.0, 6.6], [8.5, 11.2, 7.0], "dark")]
        if level > 2:
            e += pair(box([6.65, 7.2, -9.2], [7.15, 8.8, -6.0], "steel"))
            e.append(box([7.55, 7.55, -8.8], [8.45, 8.45, -5.6], "amber", True))
        e += pips(tier, 5.86, 9.6, 15.0)
    elif name == "friend_filter":
        e += [box([5.85, 7.4, 13.2], [6.0, 9.2, 14.8], "green", True), box([5.8, 7.3, 13.1], [5.85, 9.3, 14.9], "trim")]
        e.append(box([7.8, 10.85, 17.2], [8.2, 11.1, 17.7], "green", True))
    elif name == "hostile_lock":
        e += [box([10.1, 7.4, 13.2], [10.25, 9.2, 14.8], "crimson", True), box([10.15, 7.3, 13.1], [10.2, 9.3, 14.9], "trim")]
        e.append(box([7.8, 13.25, 17.6], [8.2, 13.6, 18.2], "crimson", True))
    elif name == "chain_arc":
        for i in range(level):
            z = -4.6 + i * 1.5
            e += pair(box([5.3, 7.85, z], [6.65, 8.15, z + 0.4], "steel"))
            e += pair(box([4.95, 7.9, z + 0.05], [5.3, 8.1, z + 0.35], "amber" if i % 2 == 0 else "magenta", True))
        e += pips(tier, 6.4, 9.1, -4.8)
    elif name == "pierce":
        length = [2.0, 3.6, 5.2][level - 1]
        e.append(box([7.88, 7.88, -5.6 - length], [8.12, 8.12, -5.6], "white", True))
        if level > 1:
            e.append(box([7.6, 7.6, -6.2], [8.4, 8.4, -5.6], "amber", True))
        if level > 2:
            e.append(box([7.65, 7.65, -7.6], [8.35, 8.35, -7.1], "magenta", True))
    elif name == "static_stun":
        for i in range(level):
            z = 11.8 + i * 2.3
            e += pair(box([6.15, 10.2, z], [6.65, 11.0, z + 0.5], "trim"))
            e += pair(box([6.05, 11.0, z - 0.1], [6.75, 11.7, z + 0.6], "frost", True))
        e += pips(tier, 5.86, 6.2, 14.6)
    elif name == "looting":
        for i in range(level):
            e.append(box([7.05 + i * 0.75, 10.3, 26.7], [7.6 + i * 0.75, 10.9, 27.4], "gold", True))
    elif name == "collector":
        e += [box([6.4, 4.9, 9.0], [9.6, 5.5, 11.0], "gold"), box([6.9, 4.3, 9.3], [9.1, 4.9, 10.7], "dark"),
              box([7.4, 3.8, 9.6], [8.6, 4.3, 10.4], "black"), box([7.5, 3.75, 9.7], [8.5, 3.8, 10.3], "amber", True)]
    elif name == "life_draw":
        for i in range(level):
            z = 19.2 + i * 1.6
            e += [box([8.75, 6.0, z], [9.3, 6.4, z + 1.1], "dark"), box([8.8, 6.4, z + 0.05], [9.25, 8.6, z + 1.05], "crimson", True),
                  box([8.75, 8.6, z], [9.3, 9.0, z + 1.1], "dark"), box([9.05, 6.6, z + 0.15], [9.2, 8.4, z + 0.3], "white", True)]
    return e


def augments():
    return {f"{name}_{tier}": augment(name, tier) for name, tiers in AUGMENT_TIERS.items() for tier in range(1, tiers + 1)}
