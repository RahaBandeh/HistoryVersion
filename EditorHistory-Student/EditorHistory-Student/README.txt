Text Editor with Version History - Data Structures assignment
=============================================================

Open this folder in IntelliJ IDEA (File > Open, choose the folder).
If IntelliJ asks for a JDK: File > Project Structure > Project > SDK, choose any JDK 11 or newer.

Two run configurations are ready (top-right of the IntelliJ window):
  Editor (GUI)   the editor window (class gui.Main)
  Self Check     the automatic tests (class check.SelfCheck)

Packages
  ds        DynamicArray, LinkedPositionalList - complete, you may use them
  editor    Editor and TextEditor - complete (the editor of the previous assignment)
  history   History, Version, Edit, EditSession - given, do not change
            VersionHistory - YOUR CLASS
  gui       the window - given, do not change
  check     SelfCheck - given, do not change

Your task: write history/VersionHistory.java (design your own fields and classes).
Do not use java.util collections (ArrayList, HashMap, ...) in VersionHistory.
Until VersionHistory works, the editor still works but the History tab shows
"not implemented yet: ..." in red.
