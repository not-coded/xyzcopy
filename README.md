<div align="center">

<img src="https://raw.githubusercontent.com/not-coded/xyzcopy/refs/heads/main/src/main/resources/icon.png" width=192 height=192 alt="XYZ Copy Logo" style="border-radius: 6px"/>
<br>

# XYZ Copy

[![Supports minecraft versions from 1.16](https://raw.githubusercontent.com/not-coded/not-coded/refs/heads/main/assets/badge_minecraft_1.16plus.svg)](https://minecraft.net) [![Cloth Config API](https://raw.githubusercontent.com/intergrav/devins-badges/v3/assets/cozy/requires/cloth-config-api_vector.svg)](https://www.modrinth.com/mod/cloth-config)

Adds/replaces hotkeys that copy player location and targeted block location.
</div>

## Features
- Player Location Copy
  - Copy the current position with <font color="#f54242">**%x**</font>, <font color="#42f554">**%y**</font>, <font color="#4287f5">**%z**</font>, **%yaw**, **%pitch** and **%dimension** placeholders
- Block Location Copy
  - Copy the location of the block you're looking at with <font color="#f54242">**%x**</font>, <font color="#42f554">**%y**</font>, <font color="#4287f5">**%z**</font>, **%block** and **%dimension** placeholders

- Keybinds
  - Replace the <font color="#676767">**F3 + C**</font> debug key with the custom player location copy
  - A custom keybind for copying the location of the block you're looking at and a custom keybind for opening the config screen (with support for the F3 modifier)
    - **Requires [Fabric API](https://modrinth.com/mod/fabric-api) on Fabric**

- Output
  - Copy to clipboard or send locations directly in chat
  - Customizable messages for clipboard and chat
  - Chat Color support (<font color="#42f554">**&a**</font> for green, <font color="#f54242">**&c**</font> for red, etc.)


## Building
- Clone the repository
  - `git clone https://github.com/not-coded/xyzcopy`
- Run `./gradlew chiseledBuild`
