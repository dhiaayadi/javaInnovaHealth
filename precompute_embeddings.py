import os
import numpy as np
import requests
import base64
import cv2

# Chemin vers le dossier faces/
faces_dir = "C:/Users/bilel/Downloads/ProjetPiDev3A39/ProjetPiDev3A39/faces"
# URL du serveur Flask
flask_server_url = "http://localhost:5000/extract"

def encode_image_to_base64(image_path):
    """Encode une image en base64."""
    with open(image_path, "rb") as image_file:
        encoded_string = base64.b64encode(image_file.read()).decode('utf-8')
    return encoded_string

def extract_embedding(image_path):
    """Extrait l'embedding d'une image en utilisant le serveur Flask."""
    try:
        # Encoder l'image en base64
        image_base64 = encode_image_to_base64(image_path)

        # Envoyer la requête au serveur Flask
        response = requests.post(flask_server_url, json={"image": image_base64})
        if response.status_code != 200:
            print(f"Erreur serveur Flask pour {image_path} : {response.status_code}")
            return None

        result = response.json()
        if "error" in result:
            print(f"Erreur Flask pour {image_path} : {result['error']}")
            return None

        return np.array(result["embedding"])
    except Exception as e:
        print(f"Erreur lors de l'extraction de l'embedding pour {image_path} : {e}")
        return None

def precompute_embeddings():
    # Parcourir tous les dossiers d'utilisateurs dans faces/
    for user_folder in os.listdir(faces_dir):
        user_path = os.path.join(faces_dir, user_folder)
        if not os.path.isdir(user_path):
            continue

        print(f"Pré-calcul des embeddings pour l'utilisateur : {user_folder}")

        # Liste pour stocker tous les embeddings de cet utilisateur
        embeddings_list = []

        # Parcourir les images 1.jpg à 5.jpg
        for i in range(1, 6):
            image_path = os.path.join(user_path, f"{i}.jpg")
            if not os.path.exists(image_path):
                print(f"Image non trouvée : {image_path}")
                continue

            # Extraire l'embedding via le serveur Flask
            embedding = extract_embedding(image_path)
            if embedding is not None:
                embeddings_list.append(embedding)
            else:
                print(f"Échec de l'extraction de l'embedding pour {image_path}")

        # Sauvegarder tous les embeddings dans un seul fichier pour cet utilisateur
        if embeddings_list:
            embeddings_array = np.array(embeddings_list)
            embeddings_save_path = os.path.join(user_path, "embeddings.npy")
            np.save(embeddings_save_path, embeddings_array)
            print(f"Embeddings sauvegardés pour {user_folder} dans {embeddings_save_path}")

if __name__ == "__main__":
    precompute_embeddings()