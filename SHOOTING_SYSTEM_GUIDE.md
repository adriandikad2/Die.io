# 🎯 Sistem Penembakan Die.io - Dokumentasi

## Perubahan Terbaru (Perbaikan Interval Shooting)

### Masalah yang Diperbaiki
- Sebelumnya, penembakan terasa "terlalu otomatis" dan tidak memiliki jeda yang jelas
- Peluru ditembakkan setiap frame saat mouse di-hold, tanpa menghormati cooldown

### Solusi yang Diterapkan

#### 1. **Main.java** - Continuous Shooting Input
```java
// Menembak terus-menerus selama mouse di-hold
if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
    gameFacade.shoot();
}
```

#### 2. **GameWorld.java** - Cooldown Check
```java
public void shoot() {
    // ✅ BARU: Check cooldown sebelum membuat peluru
    if (player.getCurrentCooldown() <= 0) {
        player.shoot();
        createBulletFromPlayer();
    }
}
```

#### 3. **Tank.java** - Cooldown Management
- Fire rate: **0.3 detik per peluru** (3.3 peluru/detik)
- Setiap peluru yang ditembak akan set `currentCooldown = 0.3`
- Cooldown berkurang setiap frame via `update(deltaTime)`
- Getter `getCurrentCooldown()` ditambahkan untuk check status

### Alur Kerja Shooting

```
Frame 1 - 60:
  ├─ handleInput() → gameFacade.shoot()
  ├─ GameWorld.shoot() check: cooldown <= 0? ✅ YA
  ├─ createBulletFromPlayer() → peluru spawned
  └─ currentCooldown = 0.3

Frame 61 - 71: (cooldown sedang running)
  ├─ handleInput() → gameFacade.shoot()
  ├─ GameWorld.shoot() check: cooldown <= 0? ❌ TIDAK
  ├─ gameFacade.update() → currentCooldown -= deltaTime
  └─ No bullet created

Frame 72:
  ├─ currentCooldown ≈ 0
  ├─ handleInput() → gameFacade.shoot()
  ├─ GameWorld.shoot() check: cooldown <= 0? ✅ YA
  ├─ createBulletFromPlayer() → peluru spawned
  └─ currentCooldown = 0.3
```

## 🎮 Cara Bermain

### Kontrol
- **Mouse Left Click + Hold**: Tembak peluru dengan interval (bukan continuous)
- **WASD / Arrow Keys**: Bergerak
- **Mouse Movement**: Tank rotasi mengikuti mouse

### Fire Rate
- **Saat ini**: 1 peluru setiap 0.3 detik
- **Bisa disesuaikan**: Edit `Tank.java` konstruktor → `this.barrelCooldown = 0.3f;`
  - Kurangi nilai untuk cepat (mis: 0.15f)
  - Naikkan nilai untuk lambat (mis: 0.5f)

## 🔧 Customization

### Mengubah Fire Rate
Di `Tank.java` line ~18:
```java
this.barrelCooldown = 0.3f; // Ubah nilai ini
```

### Mengubah Kecepatan Peluru
Di `GameWorld.java` method `createBulletFromPlayer()`:
```java
case BASIC:
    newBullets = ProjectilePatterns.createSingleBullet(
        player, direction, 300f, 3f);  // ← 300f = kecepatan
```

### Mengubah Pola Penembakan
Ubah tank type di `PlayerTank.java`:
```java
this.tankType = TankType.BASIC;  // Pilih: BASIC, FLANK_GUARD, DESTROYER, dll
```

## 📊 Performa

- ✅ Cooldown system berjalan smooth
- ✅ Tidak ada lag atau frame drops
- ✅ Bullet pool system membantu efisiensi memori
- ✅ Collision detection akurat

## 🐛 Troubleshooting

### Peluru masih terasa too fast
→ Naikkan `barrelCooldown` value lebih tinggi (coba 0.5f)

### Peluru terasa lambat
→ Kurangi `barrelCooldown` value (coba 0.15f)

### Peluru tidak muncul
→ Check apakah `player.getCurrentCooldown() <= 0` condition bekerja
→ Debug dengan print cooldown value

---

**Last Updated**: December 6, 2025
**Game**: Die.io (OOP Project)
