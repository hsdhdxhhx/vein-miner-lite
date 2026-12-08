# VeinMinerLite

VeinMinerLite is a Paper 1.21+ plugin that mines connected ore veins when a player breaks an ore block. Regular and deepslate variants of the same ore are treated as part of the same vein.

## Features

- Finds connected ore blocks using breadth-first search up to a configurable block limit (default 32).
- Matches regular and deepslate ore variants together (such as `IRON_ORE` and `DEEPSLATE_IRON_ORE`).
- Breaks blocks with the player's held tool so Fortune, Silk Touch, and vanilla ore experience drops behave normally.
- Applies tool durability damage respecting Unbreaking and optionally stops at 1 remaining durability to prevent breaking the pickaxe.
- Configurable sneak, pickaxe, Creative mode, and allowed ore settings.

## Commands and Permissions

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/veinminer toggle` | Toggle vein mining on or off for yourself | `veinminer.use` | `true` |
| `/veinminer reload` | Reload `config.yml` | `veinminer.admin` | `op` |

Command alias: `/vm`

## Default `config.yml`

```yaml
max-blocks: 32
require-sneak: true
require-pickaxe: true
ignore-creative: true
allow-tool-break: false

allowed-ores:
  - COAL_ORE
  - DEEPSLATE_COAL_ORE
  - COPPER_ORE
  - DEEPSLATE_COPPER_ORE
  - IRON_ORE
  - DEEPSLATE_IRON_ORE
  - GOLD_ORE
  - DEEPSLATE_GOLD_ORE
  - REDSTONE_ORE
  - DEEPSLATE_REDSTONE_ORE
  - LAPIS_ORE
  - DEEPSLATE_LAPIS_ORE
  - DIAMOND_ORE
  - DEEPSLATE_DIAMOND_ORE
  - EMERALD_ORE
  - DEEPSLATE_EMERALD_ORE
  - NETHER_GOLD_ORE
  - NETHER_QUARTZ_ORE
  - ANCIENT_DEBRIS
```

## Requirements

- Paper or Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
