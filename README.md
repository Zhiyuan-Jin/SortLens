# SortLens

**中文 · Deutsch**　|　Offline · Java 17+ · [MIT](LICENSE)

## 冒泡排序调试室

下载并解压项目，用现代浏览器打开 [index.html](index.html)。单独保存这个文件也能使用，无需安装 Java 或启动服务器。输入和练习进度只存在当前页面，刷新后重置。

### 试一遍「提前退出」

1. 选择第三题，点击「找最短反例」。输入会变为 `[1, 1, 0, 1]`。
2. 逐步执行。中间两个数交换后，数组为 `[1, 0, 1, 1]`。最后两个数相等，此时变量 `swapped` 应该是什么值？
3. 观察第 6 行，选一个修复方案。正确后对照修复前后的通过数，再播放一遍，检查 0 如何移动到开头。
4. 用「还原本题」重试。将进度条拖到结尾可以直接检查结果。焦点在页面空白处时，用左右键单步移动、空格播放或暂停。

蓝柱显示相对大小，数字是实际值，横轴为从 0 开始的下标。橙色表示刚比较的一对，红色标出结束时第一对相邻逆序元素。输入最多 10 个 −99 到 99 的整数，空数组写作 `[]`。

网页按长度从小到大枚举取值为 0、1、2 的数组，最长 4 个元素，共 121 组。每题的最短反例和测试通过数均由页面实际计算。修复选项对应预设算法，网页不会编译或运行用户代码。通过有限测试不能证明所有输入都正确。

## Bubble Sort im Debugger

Entpacke das Projekt, öffne [index.html](index.html) im Browser und wähle **Deutsch**. Die HTML-Datei funktioniert auch einzeln und offline. Java wird nur für die Kommandozeile und die Entwicklung benötigt. Die Seite speichert keine Eingaben. Beim Neuladen beginnt die Übung von vorn.

### Beispiel „Früher Abbruch“

1. Öffne Aufgabe 3 und wähle **Kürzestes Gegenbeispiel**. Die Eingabe ist `[1, 1, 0, 1]`.
2. Gehe schrittweise vor. Nach dem Tausch in der Mitte steht dort `[1, 0, 1, 1]`. Die letzten beiden Werte sind gleich. Was sollte jetzt in `swapped` stehen?
3. Prüfe Zeile 6. Wähle eine Korrektur und vergleiche die Testergebnisse. Spiele den korrigierten Ablauf ab und beobachte, wie die 0 nach links wandert.
4. Über **Aufgabe zurücksetzen** kannst du den Fehler erneut untersuchen. Außerhalb der Bedienelemente funktionieren die Pfeiltasten für einzelne Schritte und die Leertaste für Start und Pause.

Die Balkenhöhe zeigt die relative Größe. Die Werte stehen darüber, die Indizes darunter. Orange markiert den letzten Vergleich, Rot am Ende das erste noch falsch geordnete Nachbarpaar. Gib bis zu zehn ganze Zahlen von −99 bis 99 ein. Für ein leeres Array verwende `[]`.

Die Seite prüft alle 121 Arrays der Länge 0 bis 4 über den Werten 0, 1 und 2, beginnend mit den kürzesten. Die Antworten wählen vordefinierte Varianten aus. Der Browser kompiliert keinen Java-Code. Endlich viele Tests sind kein allgemeiner Korrektheitsbeweis.

## Java & Tests

从项目根目录执行以下命令。以下 Java 命令只需要 JDK 17 或更高版本。

Führe die Befehle im Projektverzeichnis aus. Für den Java-Teil genügt ein JDK ab Version 17.

```sh
javac --release 17 -encoding UTF-8 -d build java/SortLens.java java/SortLensTest.java
java -cp build SortLens flag 1 1 0 1
java -cp build SortLens correct 1 1 0 1
java -cp build SortLensTest
```

| Mode | 行为 | Verhalten | 示例 / Beispiel |
|---|---|---|---|
| `bound` | 跳过最后一对 | Letztes Paar ausgelassen | [1, 0] → [1, 0] |
| `once` | 只走一轮 | Nur ein Durchlauf | [1, 1, 0] → [1, 0, 1] |
| `flag` | 覆盖交换标记 | Letzter Vergleich überschreibt das Flag | [1, 1, 0, 1] → [1, 0, 1, 1] |
| `correct` | 升序参考实现 | Aufsteigende Referenz | [1, 1, 0, 1] → [0, 1, 1, 1] |

命令行接受带符号的 32 位整数。模式名后留空即可测试空数组。无效输入返回退出码 2。

Die CLI akzeptiert vorzeichenbehaftete 32-Bit-Ganzzahlen. Ohne Zahlen wird ein leeres Array getestet. Ungültige Eingaben liefern Exitcode 2.

```sh
node tests/check.cjs
```

完整检查需要 Node.js 18+ 和 JDK 17+ 均在 PATH 中，无第三方包。测试从 HTML 提取同一套执行逻辑，与 Java 逐组比对。9,841 组输入覆盖长度 0 至 8、元素为 −1、0、1 的全部数组，四种模式共 39,364 次比对。

Der vollständige Vergleich benötigt Node.js ab Version 18 und ein JDK ab Version 17 im PATH, ohne externe Pakete. Er prüft die tatsächliche Logik aus der HTML-Datei gegen Java für alle 9.841 Arrays der Länge 0 bis 8 über −1, 0 und 1. Vier Varianten ergeben 39.364 Vergleiche.

## 反馈 · Rückmeldung

报告问题时，请附上模式、输入、步骤、实际结果和预期结果。请勿上传课程原题或个人数据。

Bitte nenne Variante, Eingabe, Schritt, Ergebnis und Erwartung. Teile keine Kursunterlagen oder persönlichen Daten.
