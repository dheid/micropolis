"""The five landmarks of the classic set, one tile each, written as text.

The order is that of the tiles 1152 to 1156 of graphics/tiles.rc, which is the order of
the city classes that earn them. LANDMARK_COLORS names the colors of the signs.
"""

from pixel_art import (
    BLACK,
    BLUE,
    DARK,
    EARTH,
    FOREST,
    GRAY,
    LIGHT,
    ORANGE,
    RED,
    SKY,
    TAN,
    WHITE,
    YELLOW,
)

LANDMARK_COLORS = {
    "T": WHITE,
    "L": LIGHT,
    "t": GRAY,
    "D": DARK,
    "k": BLACK,
    "g": FOREST,
    "s": TAN,
    "E": EARTH,
    "O": ORANGE,
    "Y": YELLOW,
    "R": RED,
    "S": SKY,
    "b": BLUE,
}

# bronze on a plinth of stone; both hands hold the plan of the city before the chest
FOUNDERS_STATUE = (
    "......OOEk......",
    "......OOEk......",
    "......OOEk......",
    ".....OOOEEk.....",
    "....OOOOEEEk....",
    "....OkOOEkEk....",
    "....OkTTLkEk....",
    "....OOTTLEEk....",
    ".....kTTLkk.....",
    ".....OOOEEk.....",
    ".....OOOEEk.....",
    "....TTTTTTLk....",
    "....LLLLLLtkgg..",
    "....LYYYYLtkggg.",
    "...TTTTTTTTLkgg.",
    "...tttttttttkg..",
)

# round, seen from above, with a bowl in the middle
GRAND_FOUNTAIN = (
    ".......TT.......",
    ".....T.TT.T.....",
    "...LTTTTTTTTL...",
    "..LTSTSTTSTSTt..",
    ".LTSTSSTTSSTSTt.",
    ".LTSTSSTTSSTSTt.",
    ".LTSSLLTTLLSSTt.",
    ".LTSStLLLLtSSTt.",
    ".LTSSSttttSSSTt.",
    ".LTSbSSttSSbSTt.",
    "..LTSbSttSbSTtkg",
    "..LLTSbSSbSTttkg",
    "...LLTTTTTTttkgg",
    "....tttttttttkg.",
    "......kkkkkkgg..",
    "................",
)

CLOCK_TOWER = (
    ".......R........",
    "......RRk.......",
    ".....RRRRk......",
    "....RRRRRRk.....",
    "...RRRRRRRRk....",
    "....LYYYLLtk....",
    "....YTkTYLtk....",
    "....YTkkYLtk....",
    "....YTTTYLtk....",
    "....LYYYLLtkg...",
    "....TTTTTLtkgg..",
    "....TTbTTLtkggg.",
    "....TTbTTLtkggg.",
    "....TTTTTLtkggg.",
    "...LTTkkTLLtkgg.",
    "...LLLkkLLLtkg..",
)

# with a team of golden horses on it and the avenue through its gate
TRIUMPHAL_ARCH = (
    ".....Y.Y.YO.....",
    ".....YYYYYO.....",
    "..TTTTTTTTTTTL..",
    "..TttttttttttLk.",
    "..TLLLLLLLLLLLk.",
    ".TTTTTTTTTTTTTLk",
    "..TTTTLDDLTTTtk.",
    "..TLTLDDDDLTLtk.",
    "..TLTLDDDDLTLtk.",
    "..TLTLDDDDLTLtk.",
    "..TLTLDssDLTLtkg",
    "..TLTLssssLTLtkg",
    "..TLTLssssLTLtkg",
    ".TTTTLssssTTTLkg",
    ".tttttssssttttkg",
    "......ssss......",
)

GOLDEN_OBELISK = (
    ".......YO.......",
    "......YYOO......",
    "......YYOOk.....",
    "......YYOOk.....",
    "......YYOOk.....",
    "......YYOOk.....",
    "......YYOOk.....",
    ".....YYYOOOk....",
    ".....YYYOOOk....",
    ".....YYYOOOkg...",
    ".....YYYOOOkgg..",
    ".....YYYOOOkggg.",
    "....TTTTTTLLkgg.",
    "...LLLLLLLLttkg.",
    "..TTTTTTTTTTLLk.",
    "..ttttttttttttk.",
)

LANDMARKS = (
    FOUNDERS_STATUE,
    GRAND_FOUNTAIN,
    CLOCK_TOWER,
    TRIUMPHAL_ARCH,
    GOLDEN_OBELISK,
)
