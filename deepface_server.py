from flask import Flask, request, jsonify
import numpy as np
from deepface import DeepFace
import cv2
import os
import base64
import json

app = Flask(__name__)

# Charger le modèle DeepFace au démarrage du serveur
print("Chargement du modèle DeepFace (FaceNet)...")
model = DeepFace.build_model("Facenet")
print("Modèle DeepFace chargé avec succès.")

def normalize_image(image):
    """Normalise une image en niveaux de gris avec égalisation d'histogramme."""
    if len(image.shape) == 3:
        gray = cv2.cvtColor(image, cv2.COLOR_BGR2GRAY)
    else:
        gray = image.copy()
    normalized = cv2.equalizeHist(gray)
    return normalized

@app.route('/extract', methods=['POST'])
def extract_embedding():
    try:
        # Récupérer l'image encodée en base64 depuis la requête
        data = request.get_json()
        if 'image' not in data:
            return jsonify({'error': 'Aucune image fournie.'}), 400

        # Décoder l'image base64
        image_data = base64.b64decode(data['image'])
        nparr = np.frombuffer(image_data, np.uint8)
        image = cv2.imdecode(nparr, cv2.IMREAD_GRAYSCALE)
        if image is None:
            return jsonify({'error': 'Impossible de décoder l image.'}), 400

        # Normaliser l'image
        normalized_image = normalize_image(image)

        # Extraire l'embedding avec DeepFace
        embedding = DeepFace.represent(
            normalized_image,
            model_name="Facenet",
            enforce_detection=False,
            model=model
        )[0]["embedding"]

        # Convertir l'embedding en liste pour JSON
        embedding_list = embedding.tolist()

        return jsonify({'embedding': embedding_list}), 200

    except Exception as e:
        return jsonify({'error': str(e)}), 500

@app.route('/compare', methods=['POST'])
def compare_embeddings():
    try:
        # Récupérer les données de la requête
        data = request.get_json()
        if 'captured_embedding' not in data or 'stored_embeddings_path' not in data:
            return jsonify({'error': 'Données manquantes (captured_embedding ou stored_embeddings_path).'}),400
        # Convertir l'embedding capturé en numpy array
        captured_embedding = np.array(data['captured_embedding'])

        # Charger les embeddings stockés
        stored_embeddings_path = data['stored_embeddings_path']
        if not os.path.exists(stored_embeddings_path):
            return jsonify({'error': f'Embeddings stockés non trouvés : {stored_embeddings_path}'}), 404

        stored_embeddings = np.load(stored_embeddings_path)

        # Paramètres de comparaison
        threshold = data.get('threshold', 0.7)

        # Comparer les embeddings
        print(f"Seuil de comparaison utilisé : {threshold}")
        for embedding in stored_embeddings:
            distance = np.linalg.norm(captured_embedding - embedding)
            print(f"Distance entre les embeddings : {distance}")
            if distance < threshold:
                return jsonify({'verified': True, 'distance': float(distance)}), 200

        return jsonify({'verified': False, 'distance': float(distance)}), 200

    except Exception as e:
        return jsonify({'error': str(e)}), 500

if __name__ == "__main__":
    app.run(host='0.0.0.0', port=5000, debug=False)