# Sophisticated Shulker Accessories

NeoForge 1.21.1 mod that makes [Sophisticated Storage](https://modrinth.com/mod/sophisticated-storage) shulker boxes work in [Accessorify](https://modrinth.com/mod/accessorify)'s shulker box accessory slots. Player-facing description: [docs/MODRINTH.md](docs/MODRINTH.md).

## How it works

- `data/accessorify/tags/item/shulker_boxes.json` adds the six Sophisticated shulker boxes to the tag Accessorify fills its slot from.
- Accessorify opens every worn box as a vanilla 27-slot container read from the `minecraft:container` component. Sophisticated boxes keep their items in world saved data under an id on the stack, so `NetworkEventsMixin` takes over `NetworkEvents.openShulkerBox` for them and leaves everything else to Accessorify.
- Sophisticated Storage's own menu needs a placed block entity. `WornShulkerMenu` extends Sophisticated Core's `StorageContainerMenuBase` over a `StackStorageWrapper` instead, and `WornShulkerScreen` is the matching `StorageScreenBase`. The stack is sent with the open packet so the client builds the same storage.
- The menu closes when the box leaves its slot. The settings menu is tied to block entities, so `UpgradeSettingsTabControlMixin` drops the settings tab from this screen.

Sophisticated Storage and Sophisticated Core are all rights reserved: they are compile-only dependencies and none of their code or assets are included.

## Development

Toolchain comes from the nix flake. Dependencies are compile-only; runs take the real jars from a modpack instance.

```
nix develop -c ./gradlew build
nix develop -c ./gradlew runGameTestServer -PpackMods=<dir with sophisticatedcore, sophisticatedstorage, accessories, accessorify, fzzy_config, owo-lib and kotlinforforge jars>
nix develop -c python3 scripts/headless.py ./gradlew runClientTest -PpackMods=<dir>
nix develop -c ./gradlew modrinth -PmodrinthDryRun
```

`runClientTest` wears a box in a fresh world on a virtual display, opens it through Accessorify's packet, moves items, writes screenshots to `build/clientTest` and quits. The icon is drawn by `scripts/gen_icon.py`.
