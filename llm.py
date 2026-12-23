import time
from google import genai
from google.genai import types, errors

MODELES = ["gemini-3.5-flash", "gemini-3.8-flash", "gemini-3.1-flash-lite"]

client = genai.Client(http_options=types.HttpOptions(timeout=90000))


def demander(prompt):
    """Envoie le prompt a Gemini et renvoie sa reponse."""
    for modele in MODELES:
        for essai in range(1, 3):
            try:
                print(f"  {modele}, essai {essai}...")
                reponse = client.models.generate_content(
                    model=modele, contents=prompt
                )
                if reponse.text:
                    print("  -> reponse de", modele)
                    return reponse.text
                print("  reponse vide")
            except errors.APIError as e:
                print("  erreur", e.code)
                if e.code in (400, 401, 403):
                    raise          # probleme de cle ou de requete
                if e.code in (404, 429):
                    break          # indisponible ou quota : modele suivant
            except Exception as e:
                print("  erreur", type(e).__name__)
            time.sleep(5)
    raise RuntimeError("Aucun modele n'a repondu, reessaie plus tard.")


if __name__ == "__main__":
    print(demander("Dis bonjour en une phrase."))