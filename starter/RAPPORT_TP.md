# Rapport TP - Principes de conception

## Contexte

Ce rendu porte sur les quatre TPs du projet `starter` : KISS, DRY, YAGNI et SOLID. L'objectif etait d'analyser un code volontairement peu maintenable, puis de le refactorer en respectant le principe demande sans changer inutilement le comportement attendu.

## TP 1 - KISS

### Analyse du code de depart

Le package `com.taverne.kiss` utilisait plusieurs abstractions inutiles pour un besoin tres simple : une interface de strategie, un decorateur abstrait, un decorateur concret et une factory. Pour un unique calcul de total avec une seule regle de remise, cette architecture etait disproportionnee. Elle ajoutait de la complexite accidentelle, multipliait les fichiers et rendait la lecture moins directe.

Chaque fichier n'etait pas justifie par le besoin actuel :

- `ICalculationStrategy` n'apportait pas de flexibilite utile puisqu'il n'y avait pas plusieurs vraies implementations metier a faire varier.
- `AbstractOrderCalculatorDecorator` et `AdventurerMenuDiscountDecorator` introduisaient un pattern Decorator inutile pour une remise de 10%.
- `DiscountStrategyFactory` ajoutait une indirection artificielle.
- `TabController` contenait deja une partie de la logique metier alors qu'il aurait du seulement recevoir la requete et deleguer.

Si je repartais de zero, je garderais un controleur, un service de calcul simple, un DTO d'entree et un DTO de sortie. C'est largement suffisant pour le besoin exprime.

### Refactoring realise

La fonctionnalite a ete simplifiee autour d'un seul service : `starter/src/main/java/com/taverne/kiss/service/TabCalculationService.java`.

Le controleur `starter/src/main/java/com/taverne/kiss/controller/TabController.java` ne fait plus que deleguer. Le service :

- calcule le total des articles ;
- verifie la presence conjointe d'un `MEAL` et d'un `DRINK` ;
- applique une remise de 10% si la condition est remplie ;
- retourne le montant final.

Les classes superflues liees aux patterns Strategy / Decorator / Factory ont ete supprimees.

### Justification des fichiers restants

- `TabController` : expose l'endpoint REST.
- `TabCalculationService` : porte la regle metier de calcul.
- `OrderRequest` : represente la requete.
- `Item` : represente un article de commande.
- `CalculationResult` : represente la reponse.

Chaque fichier restant est necessaire aujourd'hui pour repondre au besoin valide.

## TP 2 - DRY

### Analyse du code de depart

Le controleur de paiement contenait trois routes avec de la logique dupliquee. La formule `price * quantity` apparaissait plusieurs fois, tout comme la taxe de 5% du roi. Le code fonctionnait, mais il etait fragile : si la formule ou le taux de taxe changeaient, il fallait modifier plusieurs methodes a la main. Cela violait directement DRY.

### Refactoring realise

La logique commune a ete extraite dans `starter/src/main/java/com/taverne/dry/service/PaymentCalculationService.java`.

Le controleur `starter/src/main/java/com/taverne/dry/controller/PaymentController.java` conserve les trois routes demandees :

- `/api/payment/warrior`
- `/api/payment/mage`
- `/api/payment/rogue`

Mais il ne contient plus aucune formule metier en dur. Le service centralise :

- le calcul de base `price * quantity` ;
- la taxe standard de 5% ;
- la surcharge specifique du guerrier.

### Interet du refactoring

Ce changement ameliore la maintenabilite :

- une evolution de formule se fait a un seul endroit ;
- les routes restent lisibles ;
- la duplication disparait du controleur ;
- le risque d'incoherence entre les endpoints diminue.

## TP 3 - YAGNI

### Analyse du code de depart

Le module reservation contenait plusieurs elements non justifies par le besoin reel :

- une interface de notification non utilisee ;
- un service meteo non branche ;
- une passerelle crypto non implementee ;
- des champs de reservation non demandes (`vipTier`, `cryptoCurrency`, `discountCodePct`, etc.) ;
- des endpoints sans valeur immediate (`/vip`, `/weather-check`) ;
- du code anticipe "au cas ou".

Ce type d'anticipation alourdit le projet, augmente la surface a maintenir et produit du code mort. La bonne reponse au principe YAGNI est de garder uniquement ce qui sert aujourd'hui.

### Refactoring realise

Le module a ete nettoye pour ne conserver que le besoin valide :

- `POST /api/reservations` pour creer une reservation ;
- `GET /api/reservations` pour les lister ;
- stockage en memoire ;
- validation du nombre de personnes entre 1 et 10.

Les suppressions inutiles ont ete faites, et la classe `starter/src/main/java/com/taverne/yagni/model/Reservation.java` ne garde plus que :

- `groupName`
- `arrivalTime`
- `guestCount`

La validation du nombre de personnes a ete ajoutee avec `@Min(1)` et `@Max(10)`. Le controleur `starter/src/main/java/com/taverne/yagni/controller/ReservationController.java` utilise `@Valid` pour renvoyer une erreur 400 sur les cas invalides.

### Reponse a l'idee "plus on anticipe, mieux c'est"

Ce projet montre l'inverse. Anticiper trop tot cree :

- du code non teste ;
- des fichiers inutiles ;
- plus de lecture et plus de confusion ;
- plus de travail quand il faut faire evoluer ou corriger le module.

Il vaut mieux implementer exactement le besoin confirme, puis etendre plus tard si une nouvelle exigence apparait reellement.

## TP 4 - SOLID

### Appreciation globale de la base initiale

La base de depart concentrait plusieurs responsabilites dans `TavernManager` : gestion de commande, verification de stock, calcul de prix, notification, journalisation et demonstration LSP. Cette structure etait rigide, peu testable et difficile a faire evoluer. Elle violait plusieurs principes SOLID en meme temps.

### S - Single Responsibility Principle

Le principe n'etait pas respecte, car `TavernManager` avait plusieurs raisons de changer. Le refactoring a introduit :

- `starter/src/main/java/com/taverne/solid/service/OrderService.java`
- `starter/src/main/java/com/taverne/solid/service/InventoryService.java`
- `starter/src/main/java/com/taverne/solid/service/PricingService.java`
- `starter/src/main/java/com/taverne/solid/service/MenuSafetyService.java`

Le controleur `starter/src/main/java/com/taverne/solid/controller/TavernManager.java` orchestre seulement les appels.

### O - Open / Closed Principle

Le code initial obligeait a modifier directement la logique de calcul pour ajouter une nouvelle regle. Le refactoring introduit une abstraction `PricingRule` dans `starter/src/main/java/com/taverne/solid/pricing/PricingRule.java` et plusieurs implementations :

- `KingTaxRule`
- `NightSurchargeRule`
- `WeekendDiscountRule`

`PricingService` recoit une liste de regles injectees et les applique sans connaitre leur detail. On peut donc ajouter une nouvelle regle sans modifier le service lui-meme.

### L - Liskov Substitution Principle

Le code initial violait LSP car `PoisonousDrink` levait une exception dans `isSafeToConsume()`, alors que `ConsumableItem` etablissait implicitement un contrat boolean. Une sous-classe ne doit pas casser ce contrat.

Le correctif applique dans `starter/src/main/java/com/taverne/solid/model/PoisonousDrink.java` consiste a retourner `false` au lieu de lancer une exception. Ainsi, une liste de `ConsumableItem` peut contenir un `PoisonousDrink` sans casser le code client.

### I - Interface Segregation Principle

L'interface `IItemActions` forcait des clients a dependre de methodes qui ne leur correspondaient pas. Elle a ete supprimee et remplacee par :

- `starter/src/main/java/com/taverne/solid/interfaces/ICookable.java`
- `starter/src/main/java/com/taverne/solid/interfaces/IPourable.java`

Deux classes simples illustrent cette segregation :

- `starter/src/main/java/com/taverne/solid/model/Bread.java`
- `starter/src/main/java/com/taverne/solid/model/Ale.java`

Chaque classe n'implemente que les operations qui la concernent.

### D - Dependency Inversion Principle

Le code initial dependait directement de `SqlNotificationRepository` et l'instanciait avec `new` dans le controleur. Cela couplait fortement le module de haut niveau a une implementation concrete.

Le refactoring introduit :

- `starter/src/main/java/com/taverne/solid/repository/INotificationRepository.java`
- `starter/src/main/java/com/taverne/solid/repository/InMemoryNotificationRepository.java`

`OrderService` depend desormais de l'abstraction `INotificationRepository`, injectee par constructeur. Le code est plus souple et plus facile a tester ou remplacer.

## Validation et limites

### Validation fonctionnelle attendue

Les modifications ont ete faites pour respecter les enonces et conserver les comportements attendus sur les endpoints existants, tout en supprimant le code inutile ou trop complexe.

### Limite de verification locale

La verification par execution n'a pas pu etre menee jusqu'au bout sur cette machine car Maven n'etait pas disponible et VS Code essayait de lancer le projet avec `javac` seul, ce qui ne permet pas de charger les dependances Spring Boot. Les changements ont donc ete realises par analyse de code et en respectant la structure standard du projet Spring.

### Tests a effectuer des que l'environnement est pret

- `POST /api/tab/calculate` avec un cas `MEAL + DRINK` puis un cas sans remise.
- `POST /api/payment/warrior`, `POST /api/payment/mage`, `POST /api/payment/rogue` avec `{"price":10,"quantity":3}`.
- `POST /api/reservations` avec `guestCount` valide puis invalide.
- `GET /api/reservations` pour verifier le stockage en memoire.
- `POST /api/order` pour verifier calcul, stock et notification.
- `GET /api/consume-check` pour verifier qu'aucune exception n'est levee.

## Conclusion

Les quatre TPs ont ete refactorises selon le principe demande :

- KISS : suppression de la complexite accidentelle ;
- DRY : centralisation de la logique dupliquee ;
- YAGNI : suppression du code anticipe et non requis ;
- SOLID : decoupage des responsabilites, extension propre des regles, respect des contrats, segregation des interfaces et inversion des dependances.

Le rendu final est plus lisible, plus maintenable et plus proche des bonnes pratiques attendues pour chaque principe.
