# Question 1
Peu de branches en parallèle et peu de commits pour certains d'entre vous. Comment vous êtes-vous répartis le travail ?

# Question 2
29 tests dont 1 qui ne passe pas. Pourquoi ce test ne passe-t-il pas ? Discutez de votre choix d'écrire de grosses méthodes de tests comme db.PacksDBTest#getPackFromAUser.

# Question 3
Pourquoi n'avoir pas utilisé un visiteur pour les types de cartes ? Quels seraient les avantages/inconvénients ? Comment pourrions-nous modifier la méthode controllers.ExerciseController#nextQuestion par exemple ?

# Question 4
Vous avez fait un code DBFirst (pas de séparation entre la db et le modèle). Discutez de ce choix.

# Question 5
Est-ce que l'abstraction via ViewsFactory et de toutes les interfaces de vues ne rendraient pas votre projet trop générique et complexe par pure spéculation ?

# Question 6
Vos contrôleurs sont parfois grands, comme controllers.ExerciseController#indicateKnowledgeLevel. Comment peut-on refactoriser cela ?

# Question 7
Que signifie "dto" pour vous ? Quelle est l'utilité des classes dans le dossier models/dto ?

# Question 8
La méthode models.PackXMLReader#readPack est très longue. Comment peut-on réduire sa taille et quel est l'intéret de le faire?

# Question 9
Lors d'une session d'étude, comment avez vous implémenté le changement d'affichage entre les cartes normales et les cartes à choix multiples ? Comment pourriez-vous améliorer le code, notamment pour la méthode controllers.ExerciseController#nextQuestion ?

# Question 10
Comment fonctionne votre gestion des exceptions dans votre architecture ?