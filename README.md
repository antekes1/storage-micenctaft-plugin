# Storage — Minecraft Paper Plugin (1.18.2)

A lightweight **combat storage plugin** for Minecraft Paper servers (1.18.2) that **temporarily hides player items during combat** — perfect for PvP servers, survival balance, and anti-abuse mechanics.

---

## Introduction

**Storage** introduces a combat-based item control system.
When a player enters combat, specific items (like ender pearls, golden apples, or totems) are **restricted or hidden** according to configurable limits. This prevents excessive item usage during fights and keeps PvP fair and balanced.

The plugin is designed for **Minecraft Paper 1.18.2**, focusing on simplicity, performance, and full configurability.

---

## Features

* ⚔ **Combat detection system**
* 📦 Automatically **hides or limits items during combat**
* ⏱ Configurable **combat duration**
* 📜 Item limits fully configurable via `config.yml`
* 💬 Custom player messages
* 🎛 Easy setup & lightweight performance
* 📌 Fully compatible with Paper 1.18.2

---

## Installation

1. Download `Storage.jar`
2. Place it into your server’s `/plugins` folder
3. Start or restart your **Paper 1.18.2** server
4. A default `Storage` folder with config will generate
5. Edit the config as needed, then reload or restart

---

## Configuration

After first run, open:

```
plugins/schowek/config.yml
```

### Example Configuration

```yml
messages:
  hello: "Siema graczu!"

settings:
  enabled: true
  combat_time: 60

limits:
  enchanted_g_apple_limit: 1
  golden_a_limit: 16
  perle_limit: 8
  cobweb_limit: 16
  totems_limit: 3
```

### Item Mapping (Internal)

```java
public final Map<String, String, Material> materials_list = new HashMap<>() {{
    put("cobweb_limit", "cobwebs", Material.COBWEB);
    put("golden_a_limit", "golden apples", Material.GOLDEN_APPLE);
    put("perle_limit", "perls", Material.ENDER_PEARL);
    put("enchanted_g_apple_limit", "enchanted golden apples", Material.ENCHANTED_GOLDEN_APPLE);
    put("totems_limit", "totems", Material.TOTEM_OF_UNDYING);
}};
```

---

## How It Works

* Player enters combat (PvP hit detected)
* Combat timer starts (`combat_time`)
* Items exceeding configured limits are **hidden or blocked**
* Once combat ends, items are restored and usable again

---

## Usage

The plugin works automatically — **no commands required** for players.

Optional welcome message (`messages.hello`) can be sent on join or plugin enable.

---

## Commands

| Command           | Description               |
| ----------------- |---------------------------|
| `/schowek ` | Restore items after fight |

---

## Permissions

| Permission        | Description         |
|-------------------|---------------------|
| `storage.restore` | Perms for restoring |

---

## Troubleshooting

**Plugin doesn’t load**

* Make sure you are using **Paper 1.18.2**
* Check console logs for errors

**Items not hiding**

* Ensure `settings.enabled: true`
* Check item limits configuration
* Make sure no other combat plugins override PvP events

**Config errors**

* Validate YAML formatting
* Restore default config if needed

---

## Contributing

Issues, feature requests, and pull requests are welcome!
Feel free to improve item handling, combat detection, or compatibility.

---

## License

Distributed under the **GPL-3.0 License** — see `LICENSE` for more information.
