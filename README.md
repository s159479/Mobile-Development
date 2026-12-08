# Mobile-Development

## Informatie student

Jasper Van Hove  
Jonas Schaerlaeken

## Planning

| deadline | taak                       | persoon |
| -------- | -------------------------- | ------- |
| 11/11    | project aanmaken           | Jonas   |
| 11/11    | firebase opzetten          | Jasper  |
| 11/11    | room klaarzetten           | Jasper  |
| 11/11    | registreren                | Jonas   |
| 11/11    | inloggen en uitloggen      | Jonas   |
| 11/11    | winkel aanmaken            | Jasper  |
| 18/11    | locatiepermissie           | Jasper  |
| 18/11    | pakketten in de buurt      | Jasper  |
| 18/11    | lijstweergave voor klant   | Jonas   |
| 18/11    | kaartweergave voor klant   | Jonas   |
| 25/11    | pakket aanbieden           | Jonas   |
| 25/11    | detailscherm               | Jonas   |
| 25/11    | reserveren                 | Jonas   |
| 25/11    | ophaalcode                 | Jonas   |
| 25/11    | mijn bestellingen          | Jasper  |
| 25/11    | favorieten                 | Jasper  |
| 2/12     | adres automatisch invullen | Jasper  |
| 2/12     | foto toevoegen             | Jasper  |
| 2/12     | eigen pakketten            | Jonas   |
| 9/12     | timer fix                  | Jonas   |
| 9/12     | navigation compose         | Jasper  |
| 9/12     | QR code voor ophaalcode    | Jasper  |
| 9/12 | eigen huisstijl + darkmode + app icon | Jonas |
| 15/12 | laatste checkup |/|
| 15/12 | loading toevoegen |/|

### Sprint 1

#### project aanmaken

- afhankelijk
  - /

- doel
  - project aanmaken in android studio

#### firebase opzetten

- afhankelijk
  - /

- doel
  - firebase account aanmaken
  - firestore opzetten
  - activeren authentication
  - security rules

#### room klaarzetten

- afhankelijk
  - project aanmaken

- doel
  - room database klaarzetten voor gebruik in de toekomst

#### registreren

- afhankelijk
  - firebase opzetten
  - project aanmaken

- doel
  - naam, email, wachtwoord, boolean klant/handelaar --> wachtwoord minstens: standaart
  - geef foutmeldingen visueel
  - email moet email zijn en mag nog niet bestaan

#### inloggen en uitloggen

- afhankelijk
  - registreren

- doel
  - inloggen nakijken of alles klopt --> email + wachtwoord
  - geef foutmeldingen visueel
  - toon foutmelding zonder internet
  - uitloggen terug naar inlog pagina sturen

#### winkel aanmaken

- afhankelijk
  - inloggen

- doel
  - naam, categorie, locatie = hardcoded for now

### Sprint 2

#### locatiepermissie

- afhankelijk
  - inloggen

- doel
  - toestemming vragen voor de locatie (nauwkeurig of bij benadering)
  - uitleg tonen waarom de locatie nodig is
  - bij weigeren: melding tonen en knop naar de app-instellingen
  - huidige locatie van de gebruiker ophalen voor later gebruik

#### pakketten in de buurt

- afhankelijk
  - locatiepermissie
  - winkel aanmaken

- doel
  - winkels en pakketten ophalen rond de locatie van de klant
  - enkel pakketten die nog beschikbaar zijn (quantityLeft > 0 en ophaaltijd nog niet voorbij)
  - gesorteerd op afstand, standaard binnen 5 km
  - wordt hergebruikt door de lijstweergave en kaartweergave voor de klant

- velden van een pakket in Firestore (bags/{bagId}), te gebruiken bij "pakket aanbieden"
  - storeId: string (uid van de handelaar = id van de winkel)
  - title, description: string
  - price: number
  - quantityTotal, quantityLeft: number (geheel getal)
  - pickupStart, pickupEnd: timestamp

#### lijstweergave voor klant

- afhankelijk
  - pakketten in de buurt
  - locatiepermissie
  - inloggen

- doel
  - klant krijgt na het inloggen een scherm met tabbladen (Ontdekken, Kaart, Bestellingen, Favorieten)
  - tabblad Ontdekken toont de beschikbare pakketten in de buurt, gesorteerd op afstand
  - per pakket: titel, winkelnaam, ophaalvenster, prijs, aantal over en afstand in km
  - de lijst wordt realtime bijgewerkt: reserveert iemand het laatste pakket, dan verdwijnt het meteen
  - toon een laadindicator tijdens het ophalen en een melding als er geen pakketten zijn
  - toon foutmelding zonder internet, met een knop om opnieuw te proberen
  - de tabbladen Bestellingen en Favorieten zijn uitgewerkt bij "mijn bestellingen" en "favorieten"

#### kaartweergave voor klant

- afhankelijk
  - pakketten in de buurt
  - locatiepermissie
  - lijstweergave voor klant

- doel
  - tabblad Kaart toont een OSMDroid-kaart met de eigen locatie en een marker per winkel met beschikbare pakketten
  - tik op een marker om de winkelnaam en het aantal pakketten te zien, met een knop "Bekijk"
  - gebruikt dezelfde gegevens als de lijstweergave, dus ook realtime bijgewerkt
  - toon een laadindicator en een foutmelding met knop om opnieuw te proberen
  - de MapView volgt de levenscyclus van het scherm (onResume, onPause, onDetach)

### Sprint 3

#### detailscherm

- afhankelijk
  - pakketten in de buurt
  - lijstweergave voor klant
  - kaartweergave voor klant

- doel
  - detailscherm openen door op een pakket in de lijst te tikken of op "Bekijk" bij een marker op de kaart
  - titel, winkel, adres, beschrijving, prijs (met doorstreepte originele waarde), ophaalvenster, aantal over en afstand tonen
  - kleine kaart met de winkel
  - foto is voorlopig een plaatshouder, komt bij "foto toevoegen"

#### reserveren

- afhankelijk
  - detailscherm
  - inloggen

- doel
  - aantal kiezen, maximaal wat er nog over is
  - reserveren in een Firestore-transactie: het aantal over daalt correct, ook als twee klanten tegelijk het laatste pakket nemen
  - na het reserveren een ophaalcode van 6 tekens tonen die de klant in de winkel toont
  - geef foutmeldingen visueel: uitverkocht, geen internet, mislukt
  - lijst en kaart worden realtime bijgewerkt, een uitverkocht pakket verdwijnt meteen

- velden van een reservatie in Firestore (reservations/{id}), te gebruiken bij "mijn bestellingen"
  - bagId, storeId, customerId: string
  - quantity: number (geheel getal)
  - pickupCode: string (6 tekens)
  - status: string ("reserved")
  - createdAt: timestamp
  - extra: bagTitle, storeName: string en pickupStart, pickupEnd: timestamp

#### ophaalcode

- afhankelijk
  - reserveren

- doel
  - bij elke reservatie wordt een ophaalcode van 6 tekens gemaakt
  - de code bevat geen 0, O, 1 en I omdat die makkelijk verwisseld worden
  - de code wordt bewaard in het veld pickupCode van de reservatie (reservations/{id})
  - na het reserveren toont het detailscherm de code groot, met de tekst dat de klant ze in de winkel moet tonen
  - de code blijft zichtbaar, ook als het laatste pakket uitverkocht is en uit de lijst verdwijnt
  - de handelaar die de code controleert en de reservatie als opgehaald markeert komt later bij "eigen pakketten"

#### pakket aanbieden

- afhankelijk
  - winkel aanmaken

- doel
  - handelaar kan een pakket aanbieden via de knop "Nieuw pakket"
  - titel, beschrijving, prijs, originele waarde, aantal en ophaalvenster (begin- en einduur van vandaag)
  - geef foutmeldingen visueel: titel verplicht, prijs groter dan 0, originele waarde minstens de prijs, minstens 1 pakket, geldig uur, einduur na beginuur en nog niet voorbij
  - toon foutmelding zonder internet
  - eerst een winkel aanmaken, anders een melding
  - extra velden in bags/{bagId}: originalValue, storeName, location, active
  - foto komt later bij "foto toevoegen"

#### mijn bestellingen

- afhankelijk
  - reserveren
  - ophaalcode
  - room klaarzetten

- doel
  - tabblad Bestellingen toont de actieve en eerdere reservaties van de klant
  - actief: nog op te halen, met de ophaalcode groot erbij, eerstvolgende ophaling bovenaan
  - eerder: opgehaald, geannuleerd of niet opgehaald (ophaalvenster voorbij), nieuwste bovenaan
  - per bestelling: titel, winkel, aantal, ophaaldag en ophaalvenster en status
  - elke wijziging in Firestore wordt naar Room geschreven (CachedReservation), het scherm leest enkel uit Room zodat het ook offline werkt
  - zonder internet een melding dat je de bewaarde bestellingen ziet
  - bij uitloggen blijven de bewaarde bestellingen op de gsm; elke rij heeft de customerId, dus na opnieuw inloggen zie je enkel je eigen bestellingen terug
  - bestellingen van andere accounts op dezelfde gsm worden 30 dagen na het ophaalvenster gewist, zodat oude ophaalcodes niet blijven staan

#### favorieten

- afhankelijk
  - lijstweergave voor klant
  - detailscherm
  - room klaarzetten

- doel
  - klant markeert een winkel als favoriet met een hartje, in de lijst en op het detailscherm
  - nogmaals tikken haalt de winkel uit de favorieten
  - tabblad Favorieten toont de favoriete winkels (naam en adres), laatst toegevoegd bovenaan
  - favorieten worden enkel lokaal bewaard in Room (FavoriteStore), met de customerId erbij
  - de sleutel is (customerId, storeId) in plaats van enkel storeId zoals in de opgave: zo kan elk account dezelfde winkel als favoriet hebben
  - na uitloggen en opnieuw inloggen zie je je eigen favorieten terug, een ander account op dezelfde gsm ziet ze niet
  - verwijderen uit het tabblad toont een melding met "Ongedaan maken"
  - beperking: naam en adres worden bewaard op het moment van het hartje en niet bijgewerkt als de winkel ze later aanpast

### Sprint 4

#### foto toevoegen

- afhankelijk
  - pakket aanbieden
  - lijstweergave voor klant
  - detailscherm

- doel
  - handelaar kiest bij "Nieuw pakket" een foto uit de galerij (PickVisualMedia, geen extra permissie nodig)
  - de foto is optioneel, ze kan nog vervangen of verwijderd worden voor het opslaan
  - de foto wordt verkleind tot maximaal 800 px aan de langste zijde en als JPEG (kwaliteit 70) gecomprimeerd
  - de bytes worden Base64-tekst (NO_WRAP) in het veld photoBase64 van bags/{bagId}
  - te grote of kapotte foto: melding tonen
  - verkleinen, comprimeren en decoderen gebeurt op een achtergrondthread (Dispatchers.Default)
  - een gedecodeerde foto wordt bewaard, zodat ze niet bij elke recompositie opnieuw gedecodeerd wordt
  - kleine foto in de lijst van de klant, grote foto op het detailscherm, een icoontje als er geen foto is

#### adres automatisch invullen

- afhankelijk
  - winkel aanmaken
  - room klaarzetten

- doel
  - bij "Mijn winkel" tikt de handelaar op de kaart om een pin te zetten, daarna wordt het adres automatisch ingevuld
  - reverse geocoding via Nominatim /reverse met zoom 18 en addressdetails=1: straat + huisnummer, postcode en gemeente (city, town of village)
  - de handelaar kan het ingevulde adres nog aanpassen voor het opslaan
  - eigen User-Agent, maximaal 1 aanvraag per seconde, ook als hij snel na elkaar tikt (een nieuwe tik annuleert de vorige opzoeking)
  - resultaten worden bewaard in Room (CachedAddress) met de lat/lon afgerond op 4 decimalen (ongeveer 10 m) als sleutel, zodat dezelfde plek maar één keer gevraagd wordt
  - laadindicator tijdens het opzoeken
  - geef foutmeldingen visueel: geen internet, adresdienst antwoordt niet, geen adres gevonden op die plek, met een knop om opnieuw te proberen
  - ingevulde gegevens, de pin en de foutmelding blijven staan na een rotatie, en de kaart start dan bij de pin

#### eigen pakketten

- afhankelijk
  - pakket aanbieden
  - reserveren
  - ophaalcode
  - foto toevoegen

- doel
  - de handelaar heeft een onderste navigatiebalk met de tabbladen Mijn pakketten en Mijn winkel (de klant heeft er vier)
  - het tabblad Mijn pakketten toont een lijst met alle eigen pakketten, uitloggen staat bovenaan dat tabblad
  - per pakket: foto (of icoontje), titel, prijs, ophaalvenster, aantal over en aantal reservaties (waarvan al opgehaald)
  - het aantal reservaties is de som van de aantallen van de reservaties met status reserved en collected, geannuleerde tellen niet mee
  - de lijst wordt realtime bijgewerkt (snapshots() van bags en van reservations met storeId = eigen uid)
  - pakketten waarvan het ophaalvenster voorbij is staan onderaan met de tekst "Ophaaltijd voorbij"
  - knop "Nieuw pakket" op dit scherm, laadindicator, lege lijst en foutmelding met knop om opnieuw te proberen
  - de handelaar geeft de ophaalcode van de klant in en markeert de reservatie als opgehaald (status collected), in een Firestore-transactie
  - geef foutmeldingen visueel: lege code, code niet gevonden, al opgehaald, geen internet, mislukt
  - nog niet gedaan: een pakket aanpassen of offline halen

#### timer fix

- afhankelijk
  - pakket aanbieden

- doel
  - bij "Nieuw pakket" typt de handelaar het ophaaluur niet meer als tekst (uu:mm), maar kiest het met een scrollklok zoals bij de timer van de gsm
  - de knoppen "Van" en "Tot" openen een venster met twee wielen: uren (00-23) en minuten (00-59), het geselecteerde uur staat in de middelste rij
  - het gekozen uur wordt nog steeds als "uu:mm" bewaard, dus de controles (geldig uur, einduur na beginuur, nog niet voorbij) en het opslaan bleven gelijk
  - foutmeldingen staan onder de knop van het veld
  - gekozen oplossing: uit twee varianten (klok met wijzerplaat en toetsenbord, en een cirkelvormige slider) won de klok in een UX-review; de slider had te kleine stapjes (ongeveer 7 dp per kwartier) en geen alternatief voor TalkBack
  - daarna is de wijzerplaat vervangen door de scrollwielen (liever zoals de timer van de gsm); die variant zat niet in de UX-review

#### eigen huisstijl + darkmode + app icon

- afhankelijk
  - /

- doel
  - rood als hoofdkleur, het tegengestelde van Too Good To Go; groen enkel voor goedkeuring (bv. "opgehaald"); geen paars
  - alle kleuren staan in Color.kt en worden in Theme.kt toegekend aan MaterialTheme.colorScheme (licht en donker); de schermen gebruiken enkel die rollen, geen vaste kleuren
  - groen is de rol tertiary, de oranje kleur is verwijderd
  - app-icoon: een witte omgekeerde bloem (steel boven, bloemhoofd onder) op een rode achtergrond, als vector getekend in ic_launcher_background.xml en ic_launcher_foreground.xml
  - darkmode: nieuw tabblad Instellingen (bij de klant het vijfde tabblad, bij de handelaar het derde) met een schakelaar "Donkere modus"
  - de labels van de onderste balk van de klant staan op een regel (kleinere letter), anders liep "Bestellingen" over twee regels bij vijf tabbladen
  - de keuze wordt bewaard in SharedPreferences (ThemeSettings) en geldt meteen voor de hele app; zolang er geen keuze is, volgt de app de instelling van de gsm
  - de statusbalk (klok, batterij) volgt het thema van de app, niet dat van de gsm
  - het thema van het opstartscherm volgt ook het donkere thema, zodat er geen wit scherm flitst
  - beperking: de kaarttegels van OSMDroid blijven licht
  - beperking: toestellen met Android 7 en ouder (minSdk 24) tonen nog het oude icoon

#### navigation compose

- afhankelijk
  - inloggen en uitloggen
  - lijstweergave voor klant
  - eigen pakketten

- doel
  - technische vereiste uit de opgave: Navigation Compose voor de navigatie
  - de app heeft nog maar een activity (MainActivity), alle schermen zijn bestemmingen in een NavHost
  - LoginActivity, RegisterActivity, MyStoreActivity en NewBagActivity zijn weg; login en registreren zijn gewone schermen
  - alle routes staan op een plaats (Routes.kt)
  - een ingelogde gebruiker start meteen op het startscherm voor zijn rol, anders op login
  - na inloggen, registreren of uitloggen wordt de back stack leeggemaakt, zodat terug niet naar het vorige formulier gaat
  - bij uitloggen verdwijnt het startscherm van de back stack en daarmee ook de ViewModels, zodat een volgende gebruiker niets van de vorige ziet
  - de handelaar heeft nu ook een NavHost voor zijn tabbladen, met "Nieuw pakket" als eigen bestemming (zonder onderste balk); na het opslaan een melding onderaan
  - een tabblad komt terug zoals je het verliet (saveState/restoreState), ook wat al ingetypt was bij Mijn winkel

#### QR code voor ophaalcode

- afhankelijk
  - ophaalcode
  - mijn bestellingen
  - eigen pakketten

- doel
  - extra, staat niet in de opgave: de klant ziet onder de ophaalcode ook een QR-code, op het detailscherm na het reserveren en bij een actieve bestelling
  - de QR-code bevat enkel de 6 tekens van de ophaalcode en wordt gemaakt met ZXing (core), zonder internet
  - altijd zwart op wit met een witte rand, ook in de donkere modus, anders lezen veel scanners de code niet
  - de handelaar heeft bij "Ophaalcode controleren" een knop "Scan QR-code": de camera opent (zxing-android-embedded, geen Google Play Services nodig) en de gescande code wordt ingevuld en meteen gecontroleerd, met dezelfde foutmeldingen als bij intypen
  - de camerapermissie wordt pas gevraagd na een tik op de knop, met uitleg eronder; bij weigeren kan de code nog ingetypt worden, bij definitief weigeren wordt de knop "Naar instellingen"
  - de camera is niet verplicht (uses-feature required=false), dus de app werkt ook op een toestel zonder camera
