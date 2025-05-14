# javaInnovaHealth
## 🧾 Présentation

L'application **desktop InnovaHealth** développée en **JavaFX** permet une gestion complète et ergonomique des utilisateurs, rendez-vous médicaux, réclamations, formations et offres de services depuis un poste de travail.  
Cette interface bureautique est destinée au personnel médical et aux administrateurs pour un accès rapide et sécurisé aux données de santé.

---

## 🚀 Fonctionnalités JavaFX

Module 1 : Authentification & Gestion des Utilisateurs
👥 Rôles disponibles : Patient, Médecin, Admin 
🔐 Connexion sécurisée avec CAPTCHA intégré
🤖 Connexion par reconnaissance faciale
📧 Vérification d’e-mail et réinitialisation de mot de passe
📊 Statistiques complètes :
Nombre total d’utilisateurs
Inscriptions mensuelles
Répartition patients/médecins/admins en pourcentage
Tentatives de connexion avec reconnaissance faciale
🛠️ Outils Admin : blocage/déblocage d’utilisateurs

📅 Module 2 : Gestion des Rendez-vous
📲 Confirmation automatique par SMS via Twilio API
📑 Génération de reçus PDF : nom du service, date, heure, contact
📈 Statistiques intégrées :
Répartition des rendez-vous par service
Heures de forte affluence
🔍 Recherche intelligente & tri multicritère (nom, service, date, etc.)
📝 Correction grammaticale automatique des descriptions de service via API Grammar Checker

📩 Module 3 : Gestion des Réclamations

📱 Formulaire dynamique adapté selon le type de service
📧 Envoi automatique d’e-mail aux administrateurs lors d'une réclamation envoyer
📋 Tableau de bord interactif : tri par le nom  
📝 suivi des statuts ( la réclamation en attente ou résolus) avec sa date 
📧 Réponses aux réclamation par l'admis (en vois la réponse dans le front)

🩺 Module 4 : Suivi Médical
🗂️ Dossier médical unique avec formulaire structuré
🗂️ Chaque dossier médicale possède un Rapport bien structuré sous forme de formulaire
🔍 Recherche rapide par groupe sanguin pour les dossiers
📈 Statistiques de santé : répartition des groupes sanguins
📲 Génération automatique de QR Code (API) pour chaque patient pour consulter leur dossier 
🖨️ Export PDF des dossiers médicaux

🎯 Module 5 : Gestion des Offres
🗃️ Gestion locale des données patients, commandes, services et offres
🔍 Recherche dynamique et tri multi-critères (prix, date, popularité...)
📊 statistiques :
Activité des offres (plus commandées, moins performantes...)
Revenus mensuels/annuels
Impact des sponsors
🗺️ Détection automatique de la localisation du client via API MapsTree
📧 Génération d’un e-mail de confirmation avec :
🎟️ QR Code unique
💳 Lien sécurisé pour paiement via Stripe
📝 PDF récapitulatif de la commande
🤖 Intégration IA :
Prédiction des offres populaires
Suggestions personnalisées
Optimisation selon le rapport qualité/prix

🧠 Module 6 : Gestion des Formations
➕ Ajout de nouvelles formations par l’admin
🔔 Notification instantanée pour le personnel médical
📲 Confirmation d’inscription par SMS via Twilio
💳 Paiement sécurisé via API Stripe
📊 Statistiques : nombre d’inscrits par formation
🧾 Export PDF de la liste des formations
🔍 Recherche dynamique & filtrage intelligent
❌ Filtrage des contenus via API Bad Words

## 💡 Technologies utilisées

### 🧑‍💻 Langages et Framework
- **Java 17**
- **JavaFX 20**
- **FXML** pour l’interface utilisateur
- **JDBC** pour la connexion à la base de données MySQL

### 📦 Bibliothèques et outils
- **OpenCV / Dlib** — Reconnaissance faciale
- **ZXing** — Génération de QR Code
- **JasperReports** — Exportation PDF
- **JavaMail API** — Envoi de mails (ex. confirmation)
- **FontAwesomeFX** — Icônes vectorielles
- **ControlsFX** — Composants graphiques enrichis

### 🗄 Base de données
- **MySQL** 
---

## 🖥️ Lancement de l'application

### ✅ Prérequis
- Java JDK 17+
- Scene Builder (optionnel pour édition FXML)
- IDE recommandé : IntelliJ IDEA ou Eclipse

/src
├── controller      -> Contrôleurs JavaFX (gestion d’interactions)
├── model           -> Entités métiers
├── service         -> Services (CRUD, mail, QR, etc.)
├── util            -> Utilitaires (PDF, QR, etc.)
├── view            -> Fichiers FXML (UI)
├── MainApp.java    -> Classe principale de lancement

-----Remerciment -----
Projet réalisé dans le cadre du module PIDEV 3A à Esprit School of Engineering.
Merci aux enseignants et aux collègues pour leur soutien et collaboration.
