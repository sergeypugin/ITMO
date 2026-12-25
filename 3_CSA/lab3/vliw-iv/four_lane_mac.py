def four_lane_mac(*xs: int) -> list[int]:
    """Input: first word N, then N groups of eight values:

    a0, a1, a2, a3, b0, b1, b2, b3

    For every group calculate:
        y0 = a0*b0
        y1 = a1*b1
        y2 = a2*b2
        y3 = a3*b3

    Output all results in the same order.
    """
    n = xs[0]
    if n < 0:
        return [-1]

    result = []

    for i in range(n):
        base = 1 + 8 * i

        a0, a1, a2, a3 = xs[base : base + 4]
        b0, b1, b2, b3 = xs[base + 4 : base + 8]

        y0 = a0 * b0
        y1 = a1 * b1
        y2 = a2 * b2
        y3 = a3 * b3

        if any(x < -0x80000000 or x > 0x7FFFFFFF for x in [y0, y1, y2, y3]):
            return [0xCCCCCCCC]

        result.extend([y0, y1, y2, y3])

    return result


assert four_lane_mac(1, 1, 2, 3, 4, 5, 6, 7, 8) == [5, 12, 21, 32]
assert four_lane_mac(2, 1, 2, 3, 4, 10, 20, 30, 40, -1, -2, -3, -4, 5, 6, 7, 8) == [10, 40, 90, 160, -5, -12, -21, -32]
assert four_lane_mac(0) == []
