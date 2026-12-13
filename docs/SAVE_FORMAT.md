# 💾 Save file format (`.cty`)

For the curious and for tool builders. A city is a binary file of 27,120 bytes with **big-endian 16-bit integers**.
Some editions of the original game prepend a 128-byte header; the loader skips it in files of 27,248 to 27,264 bytes (the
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

City files are untrusted input. The loader rejects files of any other size, reads no more than it needs, and replaces values the game can never produce: numbers out of range are reset
or clamped, and unknown tiles or zones sticking out of the map become dirt.

Saving writes a temporary file next to the target and moves it over the target when it is complete, so a failure
never damages the previous save. Autosaves use the same format.

The rules for changing the format are in [AGENTS.md section 6.2](../AGENTS.md#62-save-files-and-settings). The file
has no version and no room for new data such as the mode of the game; a versioned successor format is planned in
[#54](https://github.com/dheid/micropolis/issues/54).
