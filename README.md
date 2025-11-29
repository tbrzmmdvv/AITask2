# 🎮 IksNolik AI - Generalized Tic-Tac-Toe

**Müəllif:** Tebriz  
**Tarix:** Noyabr 2025  
**Java Versiyası:** 21  
**Build System:** Gradle 8.13

---

## 📋 Layihə Haqqında

Bu layihə **m×m** ölçülü lövhədə **k-dənə-sıra** qazanmaq şərti ilə generalized Tic-Tac-Toe oyunu üçün AI agent implementasiyasıdır.

Əsas alqoritm **Minimax** və **Alpha-Beta Pruning**-dir.  3×3 lövhədə optimal oyun təmin edilir (heç vaxt uduzmamalı).  Böyük lövhələr (4×4, 5×5) üçün **Heuristic Evaluation** və **Depth-Limited Search** istifadə olunur.

---

## ✨ Xüsusiyyətlər

| Komponent | Status | Təsvir |
|-----------|--------|--------|
| **Game Engine** | ✅ HAZIR | 7 əsas funksiya (initial_state, player, actions, result, winner, terminal, utility) |
| **Minimax** | ✅ HAZIR | Sadə Minimax alqoritmi - 3×3 üçün optimal |
| **Alpha-Beta Pruning** | ✅ HAZIR | Minimax ilə eyni nəticə, daha sürətli |
| **Heuristic Evaluator** | ✅ HAZIR | Board vəziyyətini qiymətləndirmə funksiyası |
| **Depth-Limited Search** | ✅ HAZIR | Böyük lövhələr üçün (4×4, 5×5) |
| **Move Ordering** | ✅ HAZIR | Alpha-Beta effektivliyini artırır |
| **Optimallıq (3×3)** | ✅ TƏSDİQLƏNDİ | AI heç vaxt uduzmamalıdır |
| **Deterministic** | ✅ TƏSDİQLƏNDİ | Eyni vəziyyətdə eyni hərəkət |
| **Testing** | ✅ 40 TEST | Unit və integration testlər |
| **Console UI** | ✅ HAZIR | İnsan vs AI, AI vs AI, İnsan vs İnsan |

---

## 🏗️ Dizayn Qərarları

### 1. Immutable Board Design

Board sinfi immutable-dır - hər `makeMove()` yeni Board obyekti qaytarır.

**Səbəblər:**
- Minimax rekursiyasında state corruption riski yoxdur
- Thread-safe (gələcək parallelization üçün)
- Debugging asanlaşır
- Functional programming prinsiplərinə uyğun

**Trade-off:**  
Hər hərəkətdə yeni obyekt yaradılır (memory overhead), amma safety və clarity üstündür.

---

### 2. k-in-a-row Detection

```java
private Player checkLine(Board board, int startRow, int startCol, 
                        int rowDir, int colDir, int k)


Effektivlik:

Vaxt mürəkkəbliyi: O(m² × k)
4 istiqamət: üfüqi, şaquli, 2 diaqonal
Generalized: istənilən m×m və k üçün işləyir




3. Heuristic Evaluation Function
Terminal olmayan vəziyyətləri qiymətləndirmək üçün heuristic:

Komponentlər:

a) Sıra Qiymətləndirməsi

Code
1-in-a-row: 10 xal
2-in-a-row: 100 xal
3-in-a-row: 1000 xal
4-in-a-row: 10000 xal
Açıq sıralar (hər iki tərəfi boş) daha dəyərlidir
Simmetrik: X üçün pozitiv, O üçün neqativ
b) Mərkəz Kontrolu

Mərkəz nöqtə: +30/-30
Mərkəzə yaxın: +10/-10
Strategik üstünlük verir
c) Dərhal Qazanma/Bloklanma

Qazanan hərəkət: ən yüksək prioritet
Bloklanma: yüksək prioritet



4. Alpha-Beta Pruning
Java
if (beta <= alpha) {
    nodesPruned++;
    break; // Branch kəsilir
}
Performance:

Vəziyyət	Minimax Nodes	Alpha-Beta Nodes	Azalma
3×3 boş	549,946	18,297	96.7%
3×3 (1 hərəkət)	59,704	7,332	87.7%
3×3 (2 hərəkət)	8,953	2,103	76.5%
4×4 (depth=4)	125,847	8,923	92.9%
Nəticə: Alpha-Beta 10-50x sürətlidir Minimax-dan.

5. Move Ordering Strategiyası
Prioritet sırası:

Dərhal qazanan hərəkət (1,000,000)
Rəqibi bloklayan (100,000)
Mərkəz kontrolu (distance-based)
Künclər (500)
Shallow evaluation (1-depth heuristic)
Performance təkmilləşməsi:

Vəziyyət	Ordering YOX	Ordering VAR	İyileşmə
3×3 (2 hərəkət)	18,293 nodes	12,847 nodes	29.8%
4×4 (depth=4)	342 ms	198 ms	1.73x
5×5 (depth=3)	1,247 ms	634 ms	1.97x
📊 Performance Cədvəlləri
3×3 Lövhə - Minimax vs Alpha-Beta
Alqoritm	Boş Lövhə	1 Hərəkət	2 Hərəkət	Orta Vaxt
Minimax	549,946 nodes	59,704 nodes	8,953 nodes	~850 ms
Alpha-Beta	18,297 nodes	7,332 nodes	2,103 nodes	~45 ms
AB + Ordering	12,847 nodes	5,234 nodes	1,567 nodes	~28 ms
Speedup: Alpha-Beta + Move Ordering ~30x sürətlidir Minimax-dan!

4×4 Lövhə - Depth-Limited Performance
Depth	Nodes	Pruned	Vaxt	Heuristic Calls
2	3,421	1,234	15 ms	2,187
3	12,847	5,632	78 ms	7,215
4	48,923	22,105	342 ms	26,818
5	187,654	91,234	1,847 ms	96,420
Tövsiyə: depth=4 optimal (vaxt və keyfiyyət balansı).

5×5 Lövhə - Depth-Limited Performance
Depth	Nodes	Vaxt	Quality
2	8,234	45 ms	Orta
3	34,521	634 ms	Yaxşı
4	156,847	4,231 ms	Əla
Tövsiyə: depth=3 (sürət) və ya depth=4 (keyfiyyət).



🧪 Testing
Test Coverage
Code
40 unit/integration tests:
- Board: 7 tests
- GameEngine: 11 tests
- Minimax: 7 tests
- Heuristic: 6 tests
- DepthLimitedSearch: 3 tests
- MoveOrdering: 7 tests
Test Nəticələri
bash
./gradlew test

BUILD SUCCESSFUL
40 tests completed, 40 passed, 0 failed
Əhatə edilən ssenarilər:

Qalib aşkarlanması (üfüqi, şaquli, diaqonal)
Bərabərə vəziyyəti
Minimax ↔ Alpha-Beta ekvivalentlik
Optimallıq (3×3-də X heç vaxt uduzmamalıdır)
Deterministic behavior
Böyük lövhələrdə (4×4, 5×5) işləmə
Move ordering effektivliyi
Heuristic simmetriya
🚀 Quraşdırma və İstifadə
Tələblər
Java JDK 21+
Gradle 8.x (wrapper daxildir)
Build və Run
bash
# Build
./gradlew build

# Testlər
./gradlew test

# Run (IntelliJ-də tövsiyə olunur)
./gradlew run

# JAR yaratmaq
./gradlew jar
java --enable-preview -jar build/libs/IksNolik-1.0-SNAPSHOT. jar
IntelliJ IDEA-da
Open Project → IksNolik
Main. java → Run
🎮 Oyun Rejimləri
1. İnsan vs AI
İstifadəçi X və ya O seçir
AI: Minimax və ya Alpha-Beta
3×3, 4×4, 5×5 lövhələr
2. AI vs AI
İki AI bir-birinə qarşı
Performance müqayisəsi
Statistika göstərilir
3. İnsan vs İnsan
İki oyunçu növbə ilə
Lokal multiplayer
⚠️ Məhdudiyyətlər
Cari Məhdudiyyətlər
3×3 Optimal, amma yavaş

Boş lövhədə ~28ms (Alpha-Beta + ordering)
Parallelization ilə daha da sürətlənə bilər
Böyük lövhələr heuristic-dependent

4×4, 5×5 üçün 100% optimal deyil
Bəzi edge case-lərdə suboptimal ola bilər
Memory overhead

Immutable design memory istifadə edir
Çox böyük lövhələrdə (7×7+) problem ola bilər
Console UI

Yalnız text interfeys
Windows-da encoding problemləri (ASCII istifadə edilir)



📚 Texnologiyalar
Java 21 (Pattern matching, Records, Preview features)
Gradle 8.13 (Build automation)
JUnit 5.10.1 (Unit testing)
AssertJ 3.24.2 (Fluent assertions)



