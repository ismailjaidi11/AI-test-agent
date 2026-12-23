
import re
import shutil
import subprocess
import time
from pathlib import Path
from llm import demander

PROJET = Path(__file__).parent / "java-target"
CLASSE = PROJET / "src/main/java/robot/Robot.java"
TESTS = PROJET / "src/test/java/robot/RobotAgentTest.java"
MAX_ESSAIS = 5

PROMPT = """You are an expert Java tester.
Write a complete JUnit 5 test class for the class below.

Rules:
- The Javadoc is the specification. If the code contradicts it, trust the Javadoc.
- Test normal cases, boundary values, exceptions and state changes.
- One behaviour per test, with a clear name.
- Package: robot. Class name: RobotAgentTest.
- Reply with the Java code only.

"""

ANALYSE = """The tests below failed. The Javadoc is the specification.
Decide who is wrong, and never change a test just to make it pass.

If any test is wrong or does not compile, reply:
VERDICT: TEST_ERROR
then one sentence of explanation, then the full corrected test class
in a ```java block. Keep the tests that reveal real bugs.

If every failure is caused by the code contradicting its Javadoc, reply:
VERDICT: CODE_BUG
then list only the root causes: the method, the Javadoc rule broken,
expected and actual. A method that is correct but fails because of
another method's bug is not a bug: do not list it.

"""


def extraire_code(texte):
    """Enleve les balises ```java autour du code."""
    bloc = re.search(r"```(?:java)?\s*\n(.*?)```", texte, re.DOTALL)
    return bloc.group(1) if bloc else texte


def lancer_tests():
    """Lance mvn test. Renvoie (succes, sortie)."""
    r = subprocess.run(
        [shutil.which("mvn"), "test"], cwd=PROJET,
        capture_output=True, text=True, errors="replace",
    )
    return r.returncode == 0, r.stdout + r.stderr


def garder_erreurs(sortie):
    """Ne garde que les lignes d'erreur de Maven."""
    lignes = [l for l in sortie.splitlines() if "[ERROR]" in l]
    return "\n".join(lignes[:40])


def noter(essai, contenu):
    """Garde une trace de chaque essai dans le dossier journal."""
    journal = Path("journal")
    journal.mkdir(exist_ok=True)
    nom = f"{time.strftime('%Y%m%d_%H%M%S')}_essai{essai}.txt"
    (journal / nom).write_text(contenu, encoding="utf-8")


def analyser():
    """Renvoie (verdict, rapport).

    OK         : tests passes du premier coup
    BUG        : le code contredit sa javadoc
    A_VERIFIER : tests passes seulement apres correction des tests
    LIMITE     : nombre maximum d'essais atteint
    """
    code = CLASSE.read_text(encoding="utf-8")
    tests = extraire_code(demander(PROMPT + code))

    for essai in range(1, MAX_ESSAIS + 1):
        TESTS.write_text(tests, encoding="utf-8")
        succes, sortie = lancer_tests()
        print(f"Essai {essai} :", "SUCCES" if succes else "ECHEC")

        if succes:
            noter(essai, tests)
            if essai == 1:
                return "OK", "Tous les tests passent."
            return "A_VERIFIER", "Les tests ont ete modifies avant de passer."

        erreurs = garder_erreurs(sortie)
        avis = demander(
            f"{ANALYSE}CLASS:\n{code}\n\nTESTS:\n{tests}\n\nERRORS:\n{erreurs}"
        )
        noter(essai, f"{tests}\n\n--- ERREURS\n{erreurs}\n\n--- AVIS\n{avis}")

        if re.search(r"VERDICT:\W*CODE_BUG", avis):
            return "BUG", avis
        if "```" in avis:
            tests = extraire_code(avis)

    return "LIMITE", "Nombre maximum d'essais atteint."


if __name__ == "__main__":
    verdict, rapport = analyser()
    print("\nVERDICT :", verdict)
    print(rapport)
    Path("rapport.md").write_text(rapport, encoding="utf-8")