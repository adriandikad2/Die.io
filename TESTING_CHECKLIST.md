# ✅ Testing Checklist - Sistem Penembakan Interval

## Test Cases

### Test 1: Continuous Input dengan Proper Interval
**Objective**: Verifikasi bahwa memegang mouse click tidak menghasilkan peluru setiap frame

**Steps**:
1. Jalankan game
2. Arahkan tank ke area kosong (tidak ada enemies)
3. Tahan mouse left click selama 2 detik
4. Amati jumlah peluru yang muncul

**Expected Result**:
- ✅ Setiap ~0.3 detik muncul 1 peluru
- ✅ Dengan 60 FPS, seharusnya ~6-7 peluru dalam 2 detik (bukan 120+ peluru)
- ✅ Peluru memiliki spacing yang terlihat jelas

**Pass/Fail**: [ ] Pass [ ] Fail

---

### Test 2: Fire Rate Consistency
**Objective**: Pastikan interval penembakan konsisten

**Steps**:
1. Tahan mouse click
2. Hitung waktu antara peluru pertama dan keenam
3. Bandingkan dengan expected: ~1.5 detik (5 interval × 0.3s)

**Expected Result**:
- ✅ Waktu antara 6 peluru ≈ 1.5 detik
- ✅ Tidak ada anomali atau skip

**Pass/Fail**: [ ] Pass [ ] Fail

---

### Test 3: Barrel Rendering
**Objective**: Verifikasi tampilan barrel sudah tebal

**Steps**:
1. Jalankan game
2. Lihat barrel dari tank player

**Expected Result**:
- ✅ Barrel terlihat tebal/bulky, bukan garis tipis
- ✅ Barrel berputar mengikuti mouse movement

**Pass/Fail**: [ ] Pass [ ] Fail

---

### Test 4: Shooting Stops When Release Mouse
**Objective**: Pastikan shooting berhenti saat melepas mouse click

**Steps**:
1. Tahan mouse click 1 detik
2. Lepaskan mouse click
3. Tahan lagi setelah 0.5 detik

**Expected Result**:
- ✅ Peluru berhenti muncul saat lepas click
- ✅ Menembak lagi dengan interval yang benar saat di-hold ulang

**Pass/Fail**: [ ] Pass [ ] Fail

---

### Test 5: Movement During Shooting
**Objective**: Pastikan tank bisa bergerak sambil menembak

**Steps**:
1. Tahan mouse click
2. Tekan WASD untuk bergerak
3. Observasi peluru terus muncul dengan interval

**Expected Result**:
- ✅ Tank bergerak smooth
- ✅ Penembakan tidak terganggu
- ✅ Peluru spawn dari barrel position yang bergerak

**Pass/Fail**: [ ] Pass [ ] Fail

---

### Test 6: Damage to Enemies
**Objective**: Pastikan peluru bisa menghancurkan shapes

**Steps**:
1. Tembak ke arah shapes dengan tahan click
2. Observasi shapes yang terkena peluru

**Expected Result**:
- ✅ Shapes mendapat damage
- ✅ Shapes hancur setelah beberapa hit
- ✅ Explosion effects muncul

**Pass/Fail**: [ ] Pass [ ] Fail

---

## Hasil Test

| Test | Hasil | Catatan |
|------|-------|---------|
| Test 1: Interval | [ ] | |
| Test 2: Consistency | [ ] | |
| Test 3: Barrel | [ ] | |
| Test 4: Stop | [ ] | |
| Test 5: Movement | [ ] | |
| Test 6: Damage | [ ] | |

---

## Debugging Info

### Jika Interval Terasa Salah

Check:
1. **Fire Rate Terlalu Cepat?**
   - Naikkan `barrelCooldown` di Tank.java (coba 0.5f)
   - Verifikasi `update()` dipanggil dengan benar

2. **Fire Rate Terlalu Lambat?**
   - Kurangi `barrelCooldown` (coba 0.15f)
   - Check apakah `deltaTime` normal (~0.016s per frame @ 60 FPS)

3. **Peluru Tidak Muncul?**
   - Add debug: print `player.getCurrentCooldown()` value
   - Verifikasi `createBulletFromPlayer()` dipanggil
   - Check collision detection tidak salah

### Monitoring Frame Rate
- Ideal: 60 FPS
- Acceptable: 50-60 FPS
- Lag Zone: < 50 FPS

---

## Performance Metrics

### Sebelum Optimization
- [ ] FPS: ?
- [ ] Bullets Active: ?
- [ ] Memory: ?

### Sesudah Optimization
- [ ] FPS: 60 (target)
- [ ] Bullets Active: < 100
- [ ] Memory: Optimized with pool

---

**Date**: December 6, 2025
**Tester**: [Your Name]
**Status**: Ready for testing
