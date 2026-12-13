# 💾 Save file format (`.cty`)

For the curious and for tool builders. A city is a binary file in the classic layout of 27,120 bytes with **big-endian
16-bit integers**, followed by versioned [sections](#sections) since format version 1. Some editions of the original game prepend a 128-byte header; the loader skips it in files of 27,248 to 27,264 bytes (the
upper limit allows padding to a multiple of 128 bytes).

| Offset |                         Content                          |
|--------|----------------------------------------------------------|
| 0x0000 | History of residential levels (240 values)               |
| 0x01E0 | History of commercial levels                             |
| 0x03C0 | History of industrial levels                             |
| 0x05A0 | History of crime levels                                  |
| 0x0780 | History of pollution levels                              |
| 0x0960 | History of cash flow                                     |
| 0x0B40 | Miscellaneous values (funds, city time, tax, …)          |
| 0x0C30 | Map data, 120 × 100 tiles, stored by columns west → east |
| 0x69F0 | Sections (format version 1 and later)                    |

## Sections

The classic layout has no room for new data, so it is followed by sections:

|  Size   |                            Content                             |
|---------|----------------------------------------------------------------|
| 8 bytes | Signature, the ASCII text `SECTIONS`                           |
| 2 bytes | Format version, unsigned                                       |
| …       | Sections, each a 4-byte ASCII tag, a 32-bit length and content |

| Version |                          Content                           |
|---------|------------------------------------------------------------|
| 0       | Classic layout only: files of the original game and before |
| 1       | Signature and version, no sections yet                     |

The game reads every version up to its own and rejects newer ones with a message that asks the player to update.
It skips sections whose tag it does not know, so a new section that older games may ignore keeps the version; a
change that they must not ignore raises it. The sections may take at most 64 KiB. Releases before version 1
reject files with sections, because they only accept the classic sizes; sections must therefore never make a file
27,248 to 27,264 bytes long, which those releases would take for a classic file with a header.

## Loading and saving

City files are untrusted input. The loader rejects files of any other size or with damaged sections, reads no more
than it needs, and replaces values the game can never produce: numbers out of range are reset
or clamped, and unknown tiles or zones sticking out of the map become dirt.

Saving writes a temporary file next to the target and moves it over the target when it is complete, so a failure
never damages the previous save. Autosaves use the same format.

The rules for changing the format are in [AGENTS.md section 6.2](../AGENTS.md#62-save-files-and-settings). New data,
such as the mode of the game, goes into a new section described here.
