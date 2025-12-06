# 🎮 Die.io - Sistem Penembakan dengan Proper Interval

## 🎯 Overview

Sistem penembakan telah diperbaharui untuk memberikan **proper interval** antar peluru, bukan continuous shooting yang terlalu cepat seperti sebelumnya.

## ✨ Fitur Utama

### ✅ Continuous Input dengan Interval
- **Mouse Hold**: Tahan mouse click untuk menembak terus
- **Proper Interval**: Setiap peluru memiliki jeda yang jelas (0.3 detik default)
- **Not Rapid-Fire**: Bukan like spray gun, tapi controlled shooting

### ✅ Customizable Fire Rate
- Default: **3.3 peluru/detik** (0.3s interval)
- Mudah di-customize sesuai game balance

### ✅ Smooth Rendering
- Barrel terlihat **tebal** dan 3D (bukan garis tipis)
- Tank rotasi following mouse dengan smooth
- Explosion effects saat mengenai target

## 🎮 Cara Bermain

### Kontrol
```
Mouse Left Click + HOLD    → Tembak dengan interval
Mouse Move                 → Arahkan tank (rotasi)
WASD / Arrow Keys         → Bergerak
```

### Gameplay
1. Bergerak dengan WASD/Arrow Keys
2. Arahkan tank ke enemy dengan mouse
3. **Tahan mouse click** untuk tembak (akan shooting dengan interval otomatis)
4. Hancurkan shapes untuk gain experience
5. Level up untuk unlock tank types baru

## 🔧 Teknis - Bagaimana Sistem Bekerja

### Code Architecture

```
Input Layer (Main.java)
    └─ Continuous check: Gdx.input.isButtonPressed(LEFT)
    └─ Panggil gameFacade.shoot() setiap frame saat held

Logic Layer (GameWorld.java)
    └─ shoot() method:
       ├─ Check: player.getCurrentCooldown() <= 0?
       ├─ YES  → player.shoot() + createBulletFromPlayer()
       └─ NO   → skip (tunggu cooldown habis)

Update Layer (GameWorld.update)
    └─ Update cooldown: currentCooldown -= deltaTime
       Dijalankan setiap frame di Tank.update()

Rendering Layer (Tank.render)
    └─ Gambar barrel sebagai multiple circles
    └─ Creates thick barrel effect
```

### Cooldown Mechanism

```
Timeline Cooldown (60 FPS):
Time 0.00s  → shoot() called, cooldown = 0.3s → BULLET SPAWN ✅
Time 0.02s  → shoot() called, cooldown = 0.28s → SKIP ❌
...
Time 0.28s  → shoot() called, cooldown = 0.02s → SKIP ❌
Time 0.30s  → shoot() called, cooldown ≤ 0 → BULLET SPAWN ✅
```

## 📊 Fire Rate Settings

| Cooldown | Bullets/Sec | Use Case |
|----------|-------------|----------|
| 0.08s | 12.5 | Too fast (avoid) |
| 0.10s | 10 | Rapid fire build |
| 0.15s | 6.67 | Fast shooting |
| **0.30s** | **3.3** | **Balanced (default)** |
| 0.50s | 2 | Slow, powerful |
| 1.00s | 1 | Sniper style |

## 🛠️ Customization Guide

### Mengubah Fire Rate

Edit file: `core/src/main/java/com/finpro/frontend/game/entities/Tank.java`

Line ~18 di method `Tank()`:
```java
this.barrelCooldown = 0.3f;  // ← Ubah nilai ini

// Contoh nilai:
0.10f   // Cepat
0.20f   // Medium-cepat
0.30f   // Balanced (recommended)
0.50f   // Lambat
```

### Mengubah Bullet Speed

Edit file: `core/src/main/java/com/finpro/frontend/game/GameWorld.java`

Di method `createBulletFromPlayer()`:
```java
case BASIC:
    newBullets = ProjectilePatterns.createSingleBullet(
        player, direction, 300f, 3f);  // ← 300f = speed
    break;
```

### Mengubah Tank Type

Edit file: `core/src/main/java/com/finpro/frontend/game/entities/PlayerTank.java`

Line ~34:
```java
this.tankType = TankType.BASIC;  // Pilihan: BASIC, FLANK_GUARD, DESTROYER, etc
```

## 📈 Performance

### Optimization Features
- ✅ **Bullet Pool**: Reuse bullet objects untuk avoid memory leak
- ✅ **Entity Pool**: Efficient entity management
- ✅ **Collision Detection**: Optimized dengan spatial checks
- ✅ **Frame Rate**: Target 60 FPS

### Metrics
- FPS: 60 (consistent)
- Active Bullets: < 100 at a time
- Memory: Optimized dengan object pooling

## 🐛 Troubleshooting

### Q: Peluru masih terasa terlalu cepat
**A**: Naikkan `barrelCooldown` value lebih tinggi
```java
// Coba dari 0.3 ke 0.5
this.barrelCooldown = 0.5f;
```

### Q: Peluru terlalu lambat
**A**: Kurangi `barrelCooldown` value
```java
// Coba dari 0.3 ke 0.15
this.barrelCooldown = 0.15f;
```

### Q: Peluru tidak muncul sama sekali
**A**: Check:
1. Apakah `player.getCurrentCooldown() <= 0` condition bekerja?
2. Apakah `createBulletFromPlayer()` dipanggil?
3. Debug dengan print cooldown value

### Q: Tank tidak bisa bergerak
**A**: Pastikan WASD atau Arrow Keys tidak conflict dengan OS

## 📚 File Structure

```
Die.io/
├── core/src/main/java/com/finpro/frontend/
│   ├── Main.java                    # Entry point, input handling
│   ├── game/
│   │   ├── GameWorld.java           # ✅ shoot() dengan cooldown check
│   │   ├── entities/
│   │   │   ├── Tank.java            # ✅ Cooldown system
│   │   │   ├── PlayerTank.java      # Player tank logic
│   │   │   ├── Bullet.java          # Bullet behavior
│   │   │   └── ...
│   │   └── projectile/
│   │       └── ProjectilePatterns.java  # Bullet patterns
│   └── ...
└── DOCUMENTATION FILES (baru):
    ├── CHANGES_SUMMARY.md
    ├── SHOOTING_SYSTEM_GUIDE.md
    ├── SHOOTING_SYSTEM_VISUALIZATION.md
    └── TESTING_CHECKLIST.md
```

## 🎓 Educational Value

Sistem ini mendemonstrasikan:
- ✅ **Design Pattern**: Facade, Factory, Object Pool
- ✅ **Game Development**: Input handling, cooldown system, collision detection
- ✅ **OOP Principles**: Inheritance, Polymorphism, Encapsulation
- ✅ **Performance Optimization**: Object pooling, efficient updates

## 🚀 Next Steps (Future Improvements)

1. **Visual Feedback**
   - Cooldown bar di UI
   - Muzzle flash effect
   - Recoil animation

2. **Gameplay Features**
   - Fire rate upgrade system
   - Multiple barrel configurations
   - Special abilities

3. **Audio**
   - Shooting sound effect
   - Explosion sound
   - Background music

4. **Network**
   - Multiplayer support
   - Sync bullet positions
   - Player leaderboard

## 📝 Documentation

- **CHANGES_SUMMARY.md** - Ringkasan perubahan
- **SHOOTING_SYSTEM_GUIDE.md** - Panduan lengkap sistem
- **SHOOTING_SYSTEM_VISUALIZATION.md** - Visualisasi alur
- **TESTING_CHECKLIST.md** - Test cases dan debugging

## ✅ Status

**PRODUCTION READY** ✅

Semua fitur telah diimplementasikan dan siap untuk:
- ✅ Testing
- ✅ Gameplay
- ✅ Further development

---

**Last Updated**: December 6, 2025
**Version**: 1.1.0
**Status**: Stable
**Author**: OOP Team
