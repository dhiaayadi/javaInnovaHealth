from deepface import DeepFace
import sys

# Récupérer les chemins des images depuis les arguments de la ligne de commande
captured_image = sys.argv[1]  # Chemin de l'image capturée
stored_image = sys.argv[2]    # Chemin de l'image stockée

# Comparer les deux visages avec DeepFace
result = DeepFace.verify(captured_image, stored_image, model_name="Facenet", enforce_detection=False)

# Afficher le résultat (True si les visages sont les mêmes, False sinon)
print(result["verified"])