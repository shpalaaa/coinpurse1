# Coin Purse (Fabric 1.21.1)

The coin item `coinpurse:coin` and a wallet slot in the player inventory.

## How it works
- The slot is in the inventory screen (E), above the off-hand slot.
- Accepts ONLY coins. Stores any amount (up to 1,000,000,000), not just 64.
- Hover over the slot to see "Coins: N".
- Left click: take out ONE coin (click again to add one more to the cursor stack).
- Right click with an empty cursor: take out a stack (up to 64).
- Right click with coins on the cursor: put them all into the wallet.
- Shift+click on the slot: take out a stack straight into the inventory.
- Shift+click on coins in the inventory: move them into the wallet.
- The amount is saved between sessions and kept after death.
- To test: `/give @s coinpurse:coin 64` (or use the "Coins" creative tab).

## Trade points
- `/tradepoint <name>` places a trader (looks like a wandering trader, no AI, invulnerable) where you stand,
  or 2 blocks ahead if that spot is blocked. The name is required (up to 32 characters).
- Limits: at most 10 trade points per player, and 10 minutes between creating two of them
  (see `TradeConfig.java` to change the numbers).
- Right click your own trader: seller menu. Drag goods from the hotbar into the cells on the left
  (7 cells), click a row, type the price per item (0 is allowed) and press "OK" (whole numbers only). Goods without a price are not for sale.
  Coins earned stay in the trader; the "Collect" button moves them to your wallet.
  The "Remove" button returns the goods and coins to you and removes the trader.
- Right click someone else's trader (even if you are a seller yourself): buyer menu. Pick a good on the left and press
  buy 1 / 16 / 32 / 64. Coins are taken from the wallet slot, the goods go to the inventory.
- Everything in the menus is in Ukrainian.
- The owner picks a menu design with the "Design" button (wood / stone / forest). Customers see the same design.
  The designs are plain PNG sprites in `assets/coinpurse/textures/gui/sprites/trade/<theme>/`, so they can be repainted.
- The trader is a goblin (1.5 blocks tall). It stands still, keeps facing one side of the world and turns its head
  towards nearby players. Model: `GoblinTraderModel.java`, texture: `assets/coinpurse/textures/entity/goblin_trader.png`.
- `/tradepoint` places the trader facing the side of the world opposite to where you look
  (look north, even a bit off, and the trader faces exactly south).

## How to get the .jar
**Option 1 (Windows):** install JDK 21 or newer (https://adoptium.net/) and run `build.bat`.
The result is `build/libs/coinpurse-1.0.0.jar` (the `-sources` file is not needed).

**Option 2 (no Java needed):** upload the project contents to a new GitHub repository.
Actions tab -> latest `build` run -> Artifacts -> `coinpurse-jar`.

Requires Fabric Loader 0.16+ and Fabric API for 1.21.1. The mod is needed on the server and on every client.

## For other mods (shops, bank)
`dev.coinpurse.CoinWallet`: `get(player)`, `add(player, n)`, `remove(player, n)`.
