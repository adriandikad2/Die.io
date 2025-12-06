# 🎯 QUICK REFERENCE - Sistem Penembakan Interval

## Masalah & Solusi (Ringkas)

| Aspek | Sebelum | Sesudah |
|-------|---------|---------|
| **Peluru** | Terlalu cepat/otomatis | Interval jelas (0.3s) |
| **Fire Rate** | 12.5 shot/s | 3.3 shot/s |
| **Terasa** | Rapid-fire | Controlled |
| **Cooldown** | Tidak ada | Check di GameWorld |

## Kode Perubahan Utama

### GameWorld.java
```java
public void shoot() {
    if (player.getCurrentCooldown() <= 0) {  // ← TAMBAHAN INI
        player.shoot();
        createBulletFromPlayer();
    }
}
```

### Tank.java
```java
// Firerate
this.barrelCooldown = 0.3f;  // ← UBAH DARI 0.08f

// Getter baru
public float getCurrentCooldown() {
    return currentCooldown;
}
```

## Cara Pakai

### Normal Playing
```
MOUSE HOLD CLICK  → Tembak otomatis dengan interval
WASD/Arrow       → Bergerak
MOUSE MOVE       → Rotasi
```

### Customize Fire Rate
Edit Tank.java:
```java
this.barrelCooldown = X;  // Ubah X

Nilai: 0.1 (cepat) ... 0.5 (lambat)
Default: 0.3
```

## Timeline (Contoh @ 60FPS)

```
Frame  Time   Cooldown  Action
----   ----   --------  ------
1      0.0s   0.30→0    ✅ SHOOT
2-18   0.3s   0.30→0    ⏱️ WAIT
19     0.3s   0.00      ✅ SHOOT
20-36  0.6s   0.30→0    ⏱️ WAIT
37     0.6s   0.00      ✅ SHOOT
```

## Test Verification

Tahan mouse click 2 detik → Expected: **~6-7 peluru**

Jika:
- Lebih banyak (>15) → Naikkan barrelCooldown
- Lebih sedikit (<3) → Kurangi barrelCooldown

## File Modified

| File | Change |
|------|--------|
| GameWorld.java | shoot() method |
| Tank.java | Constructor + getCurrentCooldown() |
| Main.java | Input handling (sudah fix) |

## Status: ✅ DONE

Semua siap untuk gameplay!

---
Date: Dec 6, 2025 | Game: Die.io
