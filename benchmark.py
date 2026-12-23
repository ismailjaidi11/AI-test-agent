from pathlib import Path
from agent import CLASSE, analyser

# nom : (bon texte, texte bugge)
BUGS = {
    "0_correct": ("", ""),
    "1_limite_30": ("minutes > 30", "minutes >= 30"),
    "2_batterie_exacte": ("battery < minutes", "battery <= minutes"),
    "3_sans_plafond": ("Math.min(amount, maxBattery - battery)", "amount"),
    "4_reste_bloque": ("state == State.BLOCKED", "state == State.OVERHEATED"),
    "5_priorite": ("if (battery == 0)", "if (battery == 0 && minutes <= 30)"),
    "6_nom_espaces": ("name.isBlank()", "name.isEmpty()"),
}

original = CLASSE.read_text(encoding="utf-8")
for nom, (avant, _) in BUGS.items():
    if avant not in original:
        raise SystemExit(f"{nom} : '{avant}' introuvable, verifie Robot.java")

dossier = Path("rapports")
dossier.mkdir(exist_ok=True)
resultats = {}

try:
    for nom, (avant, apres) in BUGS.items():
        print("\n=====", nom)
        CLASSE.write_text(original.replace(avant, apres), encoding="utf-8")
        try:
            verdict, rapport = analyser()
        except Exception as e:
            verdict, rapport = "PANNE_API", str(e)
        resultats[nom] = verdict
        (dossier / f"{nom}.md").write_text(
            f"{verdict}\n\n{rapport}", encoding="utf-8")
finally:
    CLASSE.write_text(original, encoding="utf-8")   # remet le bon code
    print("\nRESULTATS")
    for nom, verdict in resultats.items():
        print(f"{nom:20} {verdict}")