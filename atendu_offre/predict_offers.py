import pandas as pd
import mysql.connector
from sklearn.ensemble import RandomForestClassifier
from sklearn.preprocessing import LabelEncoder
import json
import sys

# Connexion à la base de données
try:
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="",
        database="offre"
    )
except mysql.connector.Error as e:
    print(f"Erreur de connexion à la base de données : {e}")
    sys.exit(1)

# Récupérer les données
query = """
        SELECT c.nom AS projet, co.offre_id, COUNT(*) AS commande_count, o.remise, o.prix
        FROM commande c
                 JOIN commande_offre co ON c.id = co.commande_id
                 JOIN offre o ON co.offre_id = o.id
        GROUP BY c.nom, co.offre_id
        """
data = pd.read_sql(query, conn)

# Vérifier si les données sont vides
if data.empty:
    print("Aucune donnée récupérée de la base de données.")
    sys.exit(1)

# Fermer la connexion
conn.close()

# Préparer les données
label_encoder = LabelEncoder()
data['projet_encoded'] = label_encoder.fit_transform(data['projet'])

X = data[['projet_encoded', 'remise', 'prix']]
y = data['offre_id']

# Entraîner le modèle
model = RandomForestClassifier(n_estimators=100, random_state=42)
model.fit(X, y)

# Prédire
predictions = []
for projet in data['projet'].unique():
    projet_encoded = label_encoder.transform([projet])[0]
    avg_remise = data['remise'].mean()
    avg_prix = data['prix'].mean()
    prediction = model.predict([[projet_encoded, avg_remise, avg_prix]])[0]
    predictions.append({
        'projet': projet,
        'offre_predite': int(prediction)
    })

# Afficher les prédictions
print("Résultats des prédictions :")
for pred in predictions:
    print(f"Projet: {pred['projet']}, Offre prédite: {pred['offre_predite']}")

# Sauvegarder les prédictions
with open('predictions.json', 'w') as f:
    json.dump(predictions, f)

print("Prédictions générées avec succès.")