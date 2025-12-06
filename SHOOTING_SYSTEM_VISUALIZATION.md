# Sistem Penembakan Interval - Visualisasi

## SEBELUM (Terlalu Otomatis - Rapid)
```
Frame 1  → shoot() ✅ peluru
Frame 2  → shoot() ✅ peluru  
Frame 3  → shoot() ✅ peluru
Frame 4  → shoot() ✅ peluru
Frame 5  → shoot() ✅ peluru
Frame 6  → shoot() ✅ peluru
...
(Setiap frame shoot tanpa cek cooldown!)
```

## SESUDAH (Dengan Interval - Proper)
```
Frame 1  → shoot() check: cooldown <= 0? ✅ → peluru ditembak, cooldown = 0.3
Frame 2  → shoot() check: cooldown = 0.29? ❌ → skip, cooldown -= deltaTime
Frame 3  → shoot() check: cooldown = 0.28? ❌ → skip, cooldown -= deltaTime
Frame 4  → shoot() check: cooldown = 0.27? ❌ → skip, cooldown -= deltaTime
...
Frame 20 → shoot() check: cooldown = 0.01? ❌ → skip, cooldown -= deltaTime
Frame 21 → shoot() check: cooldown ≤ 0? ✅ → peluru ditembak, cooldown = 0.3
...

Hasil: Peluru ditembak setiap ~18-20 frame (dengan 60 FPS = setiap 0.3 detik)
```

## Timeline Contoh (60 FPS)

```
Waktu   Frame  Cooldown   Action
------  -----  ---------  ------
0.00s   1      0.30 → 0  ✅ Peluru 1 spawned
0.02s   2      0.28      ⏱️ Wait
0.03s   3      0.27      ⏱️ Wait
0.05s   4      0.25      ⏱️ Wait
...
0.28s   18     0.03      ⏱️ Wait
0.30s   19     0.01      ⏱️ Wait
0.32s   20     ≤ 0       ✅ Peluru 2 spawned (cooldown = 0.30)
...
0.60s   40     ≤ 0       ✅ Peluru 3 spawned
...
0.90s   60     ≤ 0       ✅ Peluru 4 spawned
```

## Fire Rate Configurations

| Cooldown | Bullets/Sec | Time Between | FPS @ 60 |
|----------|-------------|--------------|----------|
| 0.10s    | 10          | 100ms        | 6 frame  |
| 0.15s    | 6.67        | 150ms        | 9 frame  |
| **0.30s**| **3.33**    | **300ms**    | **18 frame** |
| 0.50s    | 2           | 500ms        | 30 frame |
| 1.00s    | 1           | 1000ms       | 60 frame |

## Code Flow Diagram

```
handleInput() [Every Frame]
    ↓
Gdx.input.isButtonPressed(LEFT)
    ↓
gameFacade.shoot()
    ↓
GameWorld.shoot()
    ↓
    ├─ if (player.getCurrentCooldown() <= 0)
    │   ├─ player.shoot()  [set cooldown to 0.3]
    │   └─ createBulletFromPlayer()  [create bullet]
    │
    └─ else
        └─ [skip - wait for cooldown]

gameFacade.update(deltaTime)
    ↓
GameWorld.update(deltaTime)
    ↓
for (Entity entity : entities)
    ├─ entity.update(deltaTime)  [includes player]
    │   ↓
    │   Tank.update(deltaTime)
    │       if (currentCooldown > 0)
    │           currentCooldown -= deltaTime
```

## Perbandingan Dengan Diep.io

| Aspek | Die.io (Kami) | Diep.io |
|-------|--------------|---------|
| Input | Mouse hold | Mouse hold |
| Fire Rate | Customizable | Berbeda per tank |
| Barrel Rendering | Thick circles | Smooth rect |
| Bullet Pattern | Spread, single, ring | Various |
| **Interval System** | ✅ Cooldown-based | ✅ Cooldown-based |

---

**Key Point**: Sekarang sistem penembakan memiliki **proper interval** yang memberikan feedback visual jelas kepada player!
