package Edunova.Controller.user;

import Edunova.Login.Dao.UserDAO;
import Edunova.Login.Dao.RiskDAO;
import Edunova.Entities.User;
import Edunova.Utils.user.SessionManager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class DashboardController {

    // ROOT
    @FXML private BorderPane rootPane;

    // SIDEBAR
    @FXML private VBox     sidebar;
    @FXML private VBox     logoBox;
    @FXML private VBox     userBox;
    @FXML private VBox     menuBox;
    @FXML private VBox     bottomBox;
    @FXML private Region   sepLogo;
    @FXML private Region   sepUser;
    @FXML private Label    lblLogo;
    @FXML private Label    lblLogoSub;
    @FXML private Label    lblAvatarInitiales;
    @FXML private Label    lblUserNom;
    @FXML private Label    lblUserRole;
    @FXML private StackPane avatarPane;
    @FXML private Label    lblTheme;
    @FXML private Button   btnToggleTheme;
    @FXML private Button   btnDeconnexion;

    // MENU BUTTONS
    @FXML private Button btnMenuDashboard;
    @FXML private Button btnMenuUsers;
    @FXML private Button btnMenuEtudiants;
    @FXML private Button btnMenuEnseignants;
    @FXML private Button btnMenuClasses;
    @FXML private Button btnMenuEvenement;  // gardé pour rétrocompatibilité (peut être null)
    @FXML private Button btnMenuForum;
    @FXML private Button btnMenuNotes;
    @FXML private Button btnMenuCours;
    @FXML private Button btnMenuCalendrier;
    @FXML private Button btnMenuEmploiTemps;

    // NAVBAR
    @FXML private HBox      navbar;
    @FXML private VBox      mainContent;
    @FXML private Label     lblPageTitre;
    @FXML private Label     lblPageSousTitre;
    @FXML private Label     lblDateHeure;
    @FXML private TextField txtRechercheGlobal;
    @FXML private Region    sepNavbar;

    // PAGES
    @FXML private ScrollPane pageDashboard;
    @FXML private VBox       pageUsers;
    @FXML private VBox       pageEtudiants;
    @FXML private VBox       pageEnseignants;
    @FXML private VBox       pageEvenement;     // ancien nom, peut être null
    @FXML private VBox       pageCalendrier;
    @FXML private VBox       pageForum;
    @FXML private VBox       dashContent;

    //  STATS LABELS
    @FXML private Label lblTotalUsers;
    @FXML private Label lblTotalAdmins;
    @FXML private Label lblTotalEnseignants;
    @FXML private Label lblTotalEtudiants;
    @FXML private Label lblEvolutionUsers;
    @FXML private Label lblActifs;
    @FXML private Label lblInactifs;
    @FXML private Label lblVueEnsemble;
    @FXML private Label lblVueSous;
    @FXML private Label lblDerniersTitle;
    @FXML private Label lblDerniersSub;
    @FXML private Label lblActifsTitle;
    @FXML private Label lblActifsLbl;
    @FXML private Label lblInactifsLbl;
    @FXML private Label lblStatUsers;
    @FXML private Label lblStatAdmins;
    @FXML private Label lblStatEnseignants;
    @FXML private Label lblStatEtudiants;

    // CARDS DASHBOARD
    @FXML private VBox     cardUsers;
    @FXML private VBox     cardAdmins;
    @FXML private VBox     cardEnseignants;
    @FXML private VBox     cardEtudiants;
    @FXML private VBox     cardDerniers;
    @FXML private VBox     cardActifs;
    @FXML private VBox     cardAIStats;
    @FXML private FlowPane flowDerniers;

    // AI STATISTICS LABELS
    @FXML private Label    lblAIStatsTitle;
    @FXML private Label    lblAIStatsSub;
    @FXML private Label    lblAIStat1Title;
    @FXML private Label    lblAIStat1Content;
    @FXML private Label    lblAIStat2Title;
    @FXML private Label    lblAIStat2Content;
    @FXML private Label    lblAIStat3Title;
    @FXML private Label    lblAIStat3Content;

    // PAGE USERS
    @FXML private FlowPane  flowCartes;
    @FXML private Label     lblCompteurUsers;
    @FXML private TextField txtRecherche;
    @FXML private Label     lblUsersGrand;
    @FXML private Label     lblUsersSous;
    @FXML private ScrollPane scrollUsers;
    
    // RISK STATISTICS PANEL
    @FXML private VBox      riskStatsPanel;
    @FXML private HBox      riskStatsContainer;
    @FXML private Label     lblRiskStatsTitle;
    @FXML private Label     lblRiskStatsSub;

    // PAGE ETUDIANTS
    @FXML private VBox      etudientsContent;
    @FXML private FlowPane  flowEtudiants;
    @FXML private Label     lblCompteurEtudiants;
    @FXML private TextField txtRechercheEtudiants;
    @FXML private Label     lblEtudiantsGrand;
    @FXML private Label     lblEtudiantsSous;
    @FXML private HBox      statsEtudiantsPanel;

    // PAGE ENSEIGNANTS
    @FXML private FlowPane  flowEnseignants;
    @FXML private Label     lblCompteurEnseignants;
    @FXML private TextField txtRechercheEnseignants;
    @FXML private Label     lblEnseignantsGrand;
    @FXML private Label     lblEnseignantsSous;
    @FXML private HBox      statsEnseignantsPanel;

    // PAGE EVENEMENT
    @FXML private Label     lblEvenementGrand;
    @FXML private Label     lblEvenementSous;

    // PAGE FORUM
    @FXML private Label     lblForumGrand;
    @FXML private Label     lblForumSous;

    private final UserDAO dao    = new UserDAO();
    private final RiskDAO riskDAO = new RiskDAO();
    private       boolean isDark = false;
    
    // Sauvegarde du contenu original du centre pour la navigation
    private javafx.scene.Node originalCenter;
    
    // Instance statique pour accès global
    private static DashboardController instance;


    //  COULEURS THÈMES


    // DARK
    private static final String D_BG_MAIN    = "#0f0f1a";
    private static final String D_BG_SIDEBAR = "#1a1a2e";
    private static final String D_BG_CARD    = "#1a1a2e";
    private static final String D_BG_NAVBAR  = "#1a1a2e";
    private static final String D_BORDER     = "#2d2d4e";
    private static final String D_TEXT_MAIN  = "#e2e8f0";
    private static final String D_TEXT_SUB   = "#64748b";
    private static final String D_TEXT_MENU  = "#94a3b8";
    private static final String D_EMOJI_BG_1 = "#2d1b69"; // violet foncé
    private static final String D_EMOJI_BG_2 = "#0c2340"; // bleu foncé
    private static final String D_EMOJI_BG_3 = "#052e1a"; // vert foncé

    // LIGHT
    private static final String L_BG_MAIN    = "#f1f5f9";
    private static final String L_BG_SIDEBAR = "#ffffff";
    private static final String L_BG_CARD    = "#ffffff";
    private static final String L_BG_NAVBAR  = "#ffffff";
    private static final String L_BORDER     = "#e2e8f0";
    private static final String L_TEXT_MAIN  = "#1e293b";
    private static final String L_TEXT_SUB   = "#64748b";
    private static final String L_TEXT_MENU  = "#475569";
    private static final String L_EMOJI_BG_1 = "#ede9fe"; // violet clair
    private static final String L_EMOJI_BG_2 = "#e0f2fe"; // bleu clair
    private static final String L_EMOJI_BG_3 = "#dcfce7"; // vert clair

    //  INITIALISATION
    @FXML
    public void initialize() {
        instance = this;
        try {
            configurerSession();
            configurerDate();
            appliquerTheme();
            appliquerRestrictionsRole();
            chargerStatistiques();
            chargerTousUsers();
        } catch (Exception e) {
            System.err.println("DashboardController.initialize: " + e.getMessage());
        }
    }

    /**
     * Applique les restrictions d'accès au menu selon le rôle de l'utilisateur connecté.
     *
     * - Administrateur : voit tout
     * - Enseignant : pas d'Utilisateurs, pas d'Espace Étudiant (mais voit Espace Enseignant
     *   qui contient la liste des cours et quiz, ainsi que Classes, Cours, Notes, Emploi, etc.)
     * - Etudiant : sidebar limitée à Cours, Notes, Emploi du temps, Classes
     *              (pas de Tableau de bord, pas d'Utilisateurs, pas d'Espace Étudiant ni Enseignant,
     *               pas de Calendrier, pas de Forum)
     * - Parent : voit uniquement Tableau de bord, Calendrier, Forum
     */
    private void appliquerRestrictionsRole() {
        String role = SessionManager.getInstance().getRole();
        if (role == null) role = "";

        // par défaut Administrateur : tout visible
        boolean voirDashboard = true;
        boolean voirUsers = true;
        boolean voirEspaceEtudiant = true;
        boolean voirEspaceEnseignant = true;
        boolean voirClasses = true;
        boolean voirEmploiTemps = true;
        boolean voirCalendrier = true;
        boolean voirForum = true;
        boolean voirNotes = true;
        boolean voirCours = true;

        switch (role) {
            case "Enseignant":
                voirUsers = false;
                voirEspaceEtudiant = false;
                break;
            case "Etudiant":
                // étudiant : Cours, Notes, Emploi du temps, Classes, Forum, Événements
                voirDashboard = false;
                voirUsers = false;
                voirEspaceEtudiant = false;
                voirEspaceEnseignant = false;
                // voirCalendrier = true → l'étudiant accède aux événements
                // voirForum = true → l'étudiant accède au forum
                break;
            case "Parent":
                voirUsers = false;
                voirEspaceEnseignant = false;
                voirEspaceEtudiant = false;
                voirClasses = false;
                voirEmploiTemps = false;
                voirNotes = false;
                voirCours = false;
                break;
            case "Administrateur":
            default:
                // tout reste visible
                break;
        }

        masquerBouton(btnMenuDashboard, voirDashboard);
        masquerBouton(btnMenuUsers, voirUsers);
        masquerBouton(btnMenuEtudiants, voirEspaceEtudiant);
        masquerBouton(btnMenuEnseignants, voirEspaceEnseignant);
        masquerBouton(btnMenuClasses, voirClasses);
        masquerBouton(btnMenuEmploiTemps, voirEmploiTemps);
        masquerBouton(btnMenuCalendrier, voirCalendrier);
        masquerBouton(btnMenuForum, voirForum);
        masquerBouton(btnMenuNotes, voirNotes);
        masquerBouton(btnMenuCours, voirCours);

        // Pour l'étudiant, on bascule sur la page Cours par défaut au démarrage
        if ("Etudiant".equals(role)) {
            javafx.application.Platform.runLater(() -> handleMenuCours());
        } else if ("Parent".equals(role)) {
            // Le parent démarre directement sur le module Événements
            javafx.application.Platform.runLater(() -> handleMenuCalendrier());
        }
    }

    private void masquerBouton(Button b, boolean visible) {
        if (b == null) return;
        b.setVisible(visible);
        b.setManaged(visible);
    }

    //  Session
    private void configurerSession() {
        SessionManager s = SessionManager.getInstance();
        lblUserNom.setText(s.getEmail());
        lblUserRole.setText(s.getRole());
        lblAvatarInitiales.setText(
                s.getEmail().substring(0, 1).toUpperCase());
    }

    //  Date
    private void configurerDate() {
        lblDateHeure.setText(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
    }


    //  TOGGLE THÈME


    @FXML
    private void handleToggleTheme() {
        isDark = !isDark;
        appliquerTheme();
    }

    private void appliquerTheme() {
      try {
        String bgMain    = isDark ? D_BG_MAIN    : L_BG_MAIN;
        String bgSidebar = isDark ? D_BG_SIDEBAR : L_BG_SIDEBAR;
        String bgCard    = isDark ? D_BG_CARD    : L_BG_CARD;
        String bgNavbar  = isDark ? D_BG_NAVBAR  : L_BG_NAVBAR;
        String border    = isDark ? D_BORDER     : L_BORDER;
        String textMain  = isDark ? D_TEXT_MAIN  : L_TEXT_MAIN;
        String textSub   = isDark ? D_TEXT_SUB   : L_TEXT_SUB;
        String textMenu  = isDark ? D_TEXT_MENU  : L_TEXT_MENU;
        String emojiBg1  = isDark ? D_EMOJI_BG_1 : L_EMOJI_BG_1;
        String emojiBg2  = isDark ? D_EMOJI_BG_2 : L_EMOJI_BG_2;
        String emojiBg3  = isDark ? D_EMOJI_BG_3 : L_EMOJI_BG_3;

        //  Root
        rootPane.setStyle(
                "-fx-background-color: " + bgMain + ";");

        //  Sidebar
        sidebar.setStyle(
                "-fx-background-color: " + bgSidebar + ";");
        sepLogo.setStyle(
                "-fx-background-color: " + border + "; -fx-pref-height: 1;");
        sepUser.setStyle(
                "-fx-background-color: " + border + "; -fx-pref-height: 1;");

        lblLogo.setStyle(
                "-fx-font-size: 36; -fx-font-weight: bold;" +
                        "-fx-text-fill: #7c3aed;");
        lblLogoSub.setStyle(
                "-fx-font-size: 10;" +
                        "-fx-text-fill: " + (isDark ? "#a78bfa" : "#7c3aed") + ";" +
                        "-fx-wrap-text: true;");

        lblUserNom.setStyle(
                "-fx-font-size: 13; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + "; -fx-padding: 8 0 2 0;");

        lblTheme.setStyle(
                "-fx-font-size: 12; -fx-text-fill: " + textMenu + ";");
        btnToggleTheme.setText(isDark ? "☀ Light" : "🌙 Dark");
        btnToggleTheme.setStyle(
                "-fx-background-color: #7c3aed; -fx-text-fill: white;" +
                        "-fx-background-radius: 20; -fx-padding: 5 16;" +
                        "-fx-font-size: 12; -fx-cursor: hand;");

        btnDeconnexion.setStyle(
                "-fx-background-color: " + (isDark ? "#2d1b1b" : "#fff0f0") + ";" +
                        "-fx-text-fill: #f87171; -fx-font-size: 13;" +
                        "-fx-background-radius: 8; -fx-padding: 11 15;" +
                        "-fx-alignment: CENTER_LEFT; -fx-cursor: hand;");

        //  Boutons menu
        String styleNormal =
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + textMenu + ";" +
                        "-fx-font-size: 13; -fx-background-radius: 8;" +
                        "-fx-padding: 11 15; -fx-alignment: CENTER_LEFT;" +
                        "-fx-cursor: hand;";
        String styleActif =
                "-fx-background-color: #7c3aed; -fx-text-fill: white;" +
                        "-fx-font-size: 13; -fx-background-radius: 8;" +
                        "-fx-padding: 11 15; -fx-alignment: CENTER_LEFT;" +
                        "-fx-cursor: hand;";

        for (Button b : new Button[]{
                btnMenuUsers, btnMenuEtudiants,
                btnMenuEnseignants, btnMenuClasses, btnMenuEvenement, btnMenuForum}) {
            if (b != null) b.setStyle(styleNormal);
        }
        btnMenuDashboard.setStyle(
                pageUsers.isVisible() ? styleNormal : styleActif);
        btnMenuUsers.setStyle(
                pageUsers.isVisible() ? styleActif : styleNormal);

        //  Navbar
        navbar.setStyle(
                "-fx-background-color: " + bgNavbar + "; -fx-padding: 15 25;");
        sepNavbar.setStyle(
                "-fx-background-color: " + border + "; -fx-pref-height: 1;");

        lblPageTitre.setStyle(
                "-fx-font-size: 26; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");

        // Masquer le sous-titre
        lblPageSousTitre.setVisible(false);
        lblPageSousTitre.setManaged(false);

        lblDateHeure.setStyle(
                "-fx-text-fill: " + textSub + ";" +
                        "-fx-font-size: 12; -fx-padding: 0 0 0 20;");

        txtRechercheGlobal.setStyle(
                "-fx-background-color: " + bgMain + ";" +
                        "-fx-text-fill: " + textMain + ";" +
                        "-fx-prompt-text-fill: " + textSub + ";" +
                        "-fx-background-radius: 20; -fx-padding: 8 15;" +
                        "-fx-border-color: " + border + "; -fx-border-radius: 20;");

        //  Main content
        mainContent.setStyle(
                "-fx-background-color: " + bgMain + ";");

        // Dashboard
        pageDashboard.setStyle(
                "-fx-background: " + bgMain + ";" +
                        "-fx-background-color: " + bgMain + ";");
        dashContent.setStyle(
                "-fx-background-color: " + bgMain + "; -fx-padding: 25;");

        lblVueEnsemble.setStyle(
                "-fx-font-size: 22; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        lblVueSous.setStyle(
                "-fx-font-size: 13; -fx-text-fill: " + textSub + ";");

        // Labels stats sous les chiffres
        lblStatUsers.setStyle(
                "-fx-text-fill: " + textSub + "; -fx-font-size: 12;");
        lblStatAdmins.setStyle(
                "-fx-text-fill: " + textSub + "; -fx-font-size: 12;");
        lblStatEnseignants.setStyle(
                "-fx-text-fill: " + textSub + "; -fx-font-size: 12;");
        lblStatEtudiants.setStyle(
                "-fx-text-fill: " + textSub + "; -fx-font-size: 12;");
        lblTotalUsers.setStyle(
                "-fx-font-size: 28; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");

        // Logos emoji — fond adapté au thème ────────────
        // Carte Users (emoji 👥)
        cardUsers.setStyle(
                "-fx-background-color: " + bgCard + ";" +
                        "-fx-background-radius: 12; -fx-padding: 20;" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-radius: 12; -fx-border-width: 1;");

        // On récupère le HBox dans cardUsers pour mettre à jour
        // le fond de l'emoji directement via les enfants
        appliquerFondEmoji(cardUsers, 0, emojiBg1);
        appliquerFondEmoji(cardAdmins, 0, emojiBg1);
        appliquerFondEmoji(cardEnseignants, 0, emojiBg2);
        appliquerFondEmoji(cardEtudiants, 0, emojiBg3);

        // Cartes dashboard
        String styleCard =
                "-fx-background-color: " + bgCard + ";" +
                        "-fx-background-radius: 12; -fx-padding: 20;" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-radius: 12; -fx-border-width: 1;";

        cardAdmins.setStyle(
                "-fx-background-color: " + bgCard + ";" +
                        "-fx-background-radius: 12; -fx-padding: 20;" +
                        "-fx-border-color: #7c3aed;" +
                        "-fx-border-radius: 12; -fx-border-width: 1;");
        cardEnseignants.setStyle(
                "-fx-background-color: " + bgCard + ";" +
                        "-fx-background-radius: 12; -fx-padding: 20;" +
                        "-fx-border-color: #0ea5e9;" +
                        "-fx-border-radius: 12; -fx-border-width: 1;");
        cardEtudiants.setStyle(
                "-fx-background-color: " + bgCard + ";" +
                        "-fx-background-radius: 12; -fx-padding: 20;" +
                        "-fx-border-color: #10b981;" +
                        "-fx-border-radius: 12; -fx-border-width: 1;");
        cardDerniers.setStyle(styleCard);
        cardActifs.setStyle(styleCard);
        cardAIStats.setStyle(styleCard);

        lblDerniersTitle.setStyle(
                "-fx-font-size: 16; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        lblDerniersSub.setStyle(
                "-fx-font-size: 11; -fx-text-fill: " + textSub + ";");
        lblActifsTitle.setStyle(
                "-fx-font-size: 14; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + "; -fx-padding: 0 0 15 0;");
        lblActifsLbl.setStyle(
                "-fx-text-fill: " + textSub + ";");
        lblInactifsLbl.setStyle(
                "-fx-text-fill: " + textSub + ";");

        // AI Statistics Labels
        lblAIStatsTitle.setStyle(
                "-fx-font-size: 16; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        lblAIStatsSub.setStyle(
                "-fx-font-size: 11; -fx-text-fill: " + textSub + ";");
        lblAIStat1Title.setStyle(
                "-fx-font-size: 13; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        lblAIStat1Content.setStyle(
                "-fx-font-size: 12; -fx-text-fill: " + textSub + "; -fx-wrap-text: true;");
        lblAIStat2Title.setStyle(
                "-fx-font-size: 13; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        lblAIStat2Content.setStyle(
                "-fx-font-size: 12; -fx-text-fill: " + textSub + "; -fx-wrap-text: true;");
        lblAIStat3Title.setStyle(
                "-fx-font-size: 13; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        lblAIStat3Content.setStyle(
                "-fx-font-size: 12; -fx-text-fill: " + textSub + "; -fx-wrap-text: true;");

        //  Page users
        pageUsers.setStyle(
                "-fx-background-color: " + bgMain + "; -fx-padding: 25;");

        // ScrollPane cartes
        if (scrollUsers != null) {
            scrollUsers.setStyle(
                    "-fx-background: " + bgMain + ";" +
                            "-fx-background-color: " + bgMain + ";" +
                            "-fx-border-color: transparent;");
        }

        flowCartes.setStyle(
                "-fx-background-color: " + bgMain + "; -fx-padding: 5;");

        lblUsersGrand.setStyle(
                "-fx-font-size: 22; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        lblUsersSous.setStyle(
                "-fx-font-size: 12; -fx-text-fill: " + textSub + ";");
        lblCompteurUsers.setStyle(
                "-fx-text-fill: " + textSub + "; -fx-font-size: 12;");

        txtRecherche.setStyle(
                "-fx-background-color: " + bgCard + ";" +
                        "-fx-text-fill: " + textMain + ";" +
                        "-fx-prompt-text-fill: " + textSub + ";" +
                        "-fx-background-radius: 8; -fx-padding: 9 15;" +
                        "-fx-border-color: " + border + "; -fx-border-radius: 8;");

        // Rafraîchir les cartes
        chargerTousUsers();
        applyThemeToRiskStats();
        afficherCartesDerniers(dao.findAll().stream().limit(5).toList());

        // PAGE ETUDIANTS (espace cours+quiz — la plupart des fx:id ont été retirés)
        if (pageEtudiants != null) pageEtudiants.setStyle(
                "-fx-background-color: " + bgMain + "; -fx-padding: 25;");
        if (lblEtudiantsGrand != null) lblEtudiantsGrand.setStyle(
                "-fx-font-size: 22; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        if (lblEtudiantsSous != null) lblEtudiantsSous.setStyle(
                "-fx-font-size: 12; -fx-text-fill: " + textSub + ";");
        if (lblCompteurEtudiants != null) lblCompteurEtudiants.setStyle(
                "-fx-text-fill: " + textSub + "; -fx-font-size: 12;");
        if (txtRechercheEtudiants != null) txtRechercheEtudiants.setStyle(
                "-fx-background-color: " + bgCard + ";" +
                        "-fx-text-fill: " + textMain + ";" +
                        "-fx-prompt-text-fill: " + textSub + ";" +
                        "-fx-background-radius: 8; -fx-padding: 9 15;" +
                        "-fx-border-color: " + border + "; -fx-border-radius: 8;");
        if (flowEtudiants != null) flowEtudiants.setStyle(
                "-fx-background-color: " + bgMain + "; -fx-padding: 5;");
        applyThemeToEtudiantsStats();

        // PAGE ENSEIGNANTS (espace cours+quiz — la plupart des fx:id ont été retirés)
        if (pageEnseignants != null) pageEnseignants.setStyle(
                "-fx-background-color: " + bgMain + "; -fx-padding: 25;");
        if (lblEnseignantsGrand != null) lblEnseignantsGrand.setStyle(
                "-fx-font-size: 22; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        if (lblEnseignantsSous != null) lblEnseignantsSous.setStyle(
                "-fx-font-size: 12; -fx-text-fill: " + textSub + ";");
        if (lblCompteurEnseignants != null) lblCompteurEnseignants.setStyle(
                "-fx-text-fill: " + textSub + "; -fx-font-size: 12;");
        if (txtRechercheEnseignants != null) txtRechercheEnseignants.setStyle(
                "-fx-background-color: " + bgCard + ";" +
                        "-fx-text-fill: " + textMain + ";" +
                        "-fx-prompt-text-fill: " + textSub + ";" +
                        "-fx-background-radius: 8; -fx-padding: 9 15;" +
                        "-fx-border-color: " + border + "; -fx-border-radius: 8;");
        if (flowEnseignants != null) flowEnseignants.setStyle(
                "-fx-background-color: " + bgMain + "; -fx-padding: 5;");
        applyThemeToEnseignantsStats();

        // PAGE EVENEMENT / CALENDRIER (peut être null si renommée)
        if (pageEvenement != null) pageEvenement.setStyle(
                "-fx-background-color: " + bgMain + "; -fx-padding: 25;");
        if (pageCalendrier != null) pageCalendrier.setStyle(
                "-fx-background-color: " + bgMain + "; -fx-padding: 25;");
        if (lblEvenementGrand != null) lblEvenementGrand.setStyle(
                "-fx-font-size: 22; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        if (lblEvenementSous != null) lblEvenementSous.setStyle(
                "-fx-font-size: 12; -fx-text-fill: " + textSub + ";");

        // PAGE FORUM
        if (pageForum != null) pageForum.setStyle(
                "-fx-background-color: " + bgMain + "; -fx-padding: 25;");
        if (lblForumGrand != null) lblForumGrand.setStyle(
                "-fx-font-size: 22; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        if (lblForumSous != null) lblForumSous.setStyle(
                "-fx-font-size: 12; -fx-text-fill: " + textSub + ";");
      } catch (NullPointerException e) {
          System.err.println("appliquerTheme: champ FXML manquant — " + e.getMessage());
      }
    }

    // Mettre à jour le fond des emojis
    private void appliquerFondEmoji(VBox card, int hboxIndex, String bgEmoji) {
        try {
            // Structure : VBox > HBox > Label(emoji)
            HBox hbox = (HBox) card.getChildren().get(hboxIndex);
            Label lblEmoji = (Label) hbox.getChildren().get(0);
            lblEmoji.setStyle(
                    "-fx-font-size: 24;" +
                            "-fx-background-color: " + bgEmoji + ";" +
                            "-fx-background-radius: 8;" +
                            "-fx-padding: 8;");
        } catch (Exception ignored) {}
    }

    //  Statistiques
    private void chargerStatistiques() {
        List<User> tous = dao.findAll();

        long total       = tous.size();
        long admins      = tous.stream()
                .filter(u -> "Administrateur".equals(u.getRoleNom())).count();
        long enseignants = tous.stream()
                .filter(u -> "Enseignant".equals(u.getRoleNom())).count();
        long etudiants   = tous.stream()
                .filter(u -> "Etudiant".equals(u.getRoleNom())).count();
        long actifs      = tous.stream().filter(User::isActif).count();
        long inactifs    = total - actifs;

        if (lblTotalUsers != null) lblTotalUsers.setText(String.valueOf(total));
        if (lblTotalAdmins != null) lblTotalAdmins.setText(String.valueOf(admins));
        if (lblTotalEnseignants != null) lblTotalEnseignants.setText(String.valueOf(enseignants));
        if (lblTotalEtudiants != null) lblTotalEtudiants.setText(String.valueOf(etudiants));
        if (lblEvolutionUsers != null) lblEvolutionUsers.setText(actifs + " comptes actifs");
        if (lblActifs != null) lblActifs.setText(String.valueOf(actifs));
        if (lblInactifs != null) lblInactifs.setText(String.valueOf(inactifs));

        afficherCartesDerniers(tous.stream().limit(5).toList());
        genererStatistiquesAI(total, admins, enseignants, etudiants, actifs, inactifs);
    }

    //  Cartes mini dashboard
    private void afficherCartesDerniers(List<User> users) {
        flowDerniers.getChildren().clear();

        String bgMini   = isDark ? "#0f0f1a" : "#f8fafc";
        String textMain = isDark ? "#e2e8f0" : "#1e293b";

        for (User u : users) {
            String couleur, emoji;
            switch (u.getRoleNom() != null ? u.getRoleNom() : "") {
                case "Administrateur" -> { couleur = "#7c3aed"; emoji = "🛡️"; }
                case "Enseignant"     -> { couleur = "#0ea5e9"; emoji = "👨‍🏫"; }
                case "Etudiant"       -> { couleur = "#10b981"; emoji = "🎓"; }
                default               -> { couleur = "#64748b"; emoji = "👤"; }
            }

            HBox carte = new HBox(12);
            carte.setAlignment(Pos.CENTER_LEFT);
            carte.setPrefWidth(280);
            carte.setStyle(styleMiniNormal(couleur, bgMini));

            String initiales = "";
            if (u.getPrenom() != null && !u.getPrenom().isEmpty())
                initiales += u.getPrenom().substring(0, 1).toUpperCase();
            if (u.getNom() != null && !u.getNom().isEmpty())
                initiales += u.getNom().substring(0, 1).toUpperCase();

            StackPane avatar = new StackPane();
            avatar.setMinSize(40, 40);
            avatar.setMaxSize(40, 40);
            avatar.setStyle(
                    "-fx-background-color: " + couleur + ";" +
                            "-fx-background-radius: 50;");
            Label lblInit = new Label(initiales);
            lblInit.setStyle(
                    "-fx-font-size: 14; -fx-font-weight: bold;" +
                            "-fx-text-fill: white;");
            avatar.getChildren().add(lblInit);

            VBox infos = new VBox(3);
            infos.setAlignment(Pos.CENTER_LEFT);

            Label lblNom = new Label(u.getPrenom() + " " + u.getNom());
            lblNom.setStyle(
                    "-fx-font-size: 13; -fx-font-weight: bold;" +
                            "-fx-text-fill: " + textMain + ";");

            HBox ligne2 = new HBox(8);
            ligne2.setAlignment(Pos.CENTER_LEFT);

            Label lblEmoji = new Label(emoji);
            lblEmoji.setStyle("-fx-font-size: 12;");

            Label lblRole = new Label(u.getRoleNom());
            lblRole.setStyle(
                    "-fx-font-size: 11; -fx-font-weight: bold;" +
                            "-fx-text-fill: " + couleur + ";");

            Label lblSep = new Label("•");
            lblSep.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11;");

            Label lblStatut = new Label(u.isActif() ? "● Actif" : "● Inactif");
            lblStatut.setStyle(
                    "-fx-font-size: 11; -fx-font-weight: bold;" +
                            "-fx-text-fill: " +
                            (u.isActif() ? "#22c55e" : "#f87171") + ";");

            ligne2.getChildren().addAll(lblEmoji, lblRole, lblSep, lblStatut);
            infos.getChildren().addAll(lblNom, ligne2);

            final String c  = couleur;
            final String bg = bgMini;
            carte.setOnMouseEntered(e -> carte.setStyle(styleMiniHover(c)));
            carte.setOnMouseExited(e  -> carte.setStyle(styleMiniNormal(c, bg)));
            carte.setOnMouseClicked(e -> afficherPage("users"));

            carte.getChildren().addAll(avatar, infos);
            flowDerniers.getChildren().add(carte);
        }
    }

    private String styleMiniNormal(String c, String bg) {
        return "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: 10; -fx-padding: 12 15;" +
                "-fx-border-color: " + c + ";" +
                "-fx-border-radius: 10; -fx-border-width: 1;" +
                "-fx-cursor: hand;";
    }

    private String styleMiniHover(String c) {
        String bgHover = isDark ? "#1a1a2e" : "#f0f4ff";
        return "-fx-background-color: " + bgHover + ";" +
                "-fx-background-radius: 10; -fx-padding: 12 15;" +
                "-fx-border-color: " + c + ";" +
                "-fx-border-radius: 10; -fx-border-width: 2;" +
                "-fx-effect: dropshadow(gaussian," + c + "66,12,0,0,0);" +
                "-fx-cursor: hand;";
    }

    //  Génération des statistiques IA
    private void genererStatistiquesAI(long total, long admins, long enseignants, long etudiants, long actifs, long inactifs) {
        try {
            // Calcul des pourcentages
            double tauxActivite = total > 0 ? (actifs * 100.0 / total) : 0;
            double tauxEtudiants = total > 0 ? (etudiants * 100.0 / total) : 0;
            double tauxEnseignants = total > 0 ? (enseignants * 100.0 / total) : 0;

            // Statistique 1: Performance des Classes
            String stat1 = genererStat1(etudiants, enseignants, tauxEtudiants);
            lblAIStat1Content.setText(stat1);

            // Statistique 2: Taux d'Assiduité
            String stat2 = genererStat2(actifs, inactifs, tauxActivite);
            lblAIStat2Content.setText(stat2);

            // Statistique 3: Analyse des Notes
            String stat3 = genererStat3(etudiants, enseignants, tauxEtudiants);
            lblAIStat3Content.setText(stat3);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String genererStat1(long etudiants, long enseignants, double tauxEtudiants) {
        if (enseignants == 0) {
            return "Aucun enseignant enregistré. Commencez par ajouter des enseignants pour optimiser la gestion des classes.";
        }
        
        double ratioEtudiantsParEnseignant = etudiants / (double) enseignants;
        
        if (ratioEtudiantsParEnseignant > 30) {
            return String.format("Ratio élevé: %.1f étudiants par enseignant. Considérez l'ajout d'enseignants supplémentaires pour améliorer la qualité pédagogique et réduire la charge de travail.", ratioEtudiantsParEnseignant);
        } else if (ratioEtudiantsParEnseignant > 20) {
            return String.format("Ratio modéré: %.1f étudiants par enseignant. La distribution est acceptable mais pourrait être optimisée pour une meilleure prise en charge individualisée.", ratioEtudiantsParEnseignant);
        } else {
            return String.format("Ratio optimal: %.1f étudiants par enseignant. Excellente configuration pour un suivi pédagogique de qualité et une attention personnalisée aux étudiants.", ratioEtudiantsParEnseignant);
        }
    }

    private String genererStat2(long actifs, long inactifs, double tauxActivite) {
        if (tauxActivite >= 90) {
            return String.format("Taux d'assiduité excellent: %.1f%% (%d actifs). L'engagement des utilisateurs est très élevé, reflétant une bonne utilisation de la plateforme.", tauxActivite, actifs);
        } else if (tauxActivite >= 75) {
            return String.format("Taux d'assiduité bon: %.1f%% (%d actifs). La majorité des utilisateurs sont engagés. Quelques efforts pourraient améliorer la participation des %d comptes inactifs.", tauxActivite, actifs, inactifs);
        } else if (tauxActivite >= 50) {
            return String.format("Taux d'assiduité modéré: %.1f%% (%d actifs). Il y a %d comptes inactifs. Envisagez des actions pour réengager les utilisateurs et améliorer la participation.", tauxActivite, actifs, inactifs);
        } else {
            return String.format("Taux d'assiduité faible: %.1f%% (%d actifs). %d comptes sont inactifs. Une intervention est recommandée pour relancer l'engagement et la participation.", tauxActivite, actifs, inactifs);
        }
    }

    private String genererStat3(long etudiants, long enseignants, double tauxEtudiants) {
        if (etudiants == 0) {
            return "Aucun étudiant enregistré. Commencez par inscrire des étudiants pour démarrer le suivi académique et l'évaluation des performances.";
        }
        
        if (tauxEtudiants > 70) {
            return String.format("Composition: %.1f%% d'étudiants. La plateforme est principalement utilisée par les étudiants. Assurez-vous que les enseignants ont accès aux outils de suivi et d'évaluation nécessaires.", tauxEtudiants);
        } else if (tauxEtudiants > 40) {
            return String.format("Composition équilibrée: %.1f%% d'étudiants. La distribution entre étudiants et personnel est bien proportionnée pour une gestion académique efficace.", tauxEtudiants);
        } else {
            return String.format("Composition: %.1f%% d'étudiants. La proportion d'étudiants est faible. Augmentez les inscriptions pour une meilleure utilisation de la plateforme académique.", tauxEtudiants);
        }
    }

    //  Cartes utilisateurs
    private void chargerTousUsers() {
        afficherCartes(dao.findAll());
        afficherStatistiquesRisque();
    }

    //  Cartes étudiants
    private void chargerTousEtudiants() {
        afficherCartesEtudiants(dao.findStudents());
        afficherStatistiquesEtudiants();
    }

    private void afficherCartesEtudiants(List<User> etudiants) {
        if (flowEtudiants == null) return;
        flowEtudiants.getChildren().clear();
        if (lblCompteurEtudiants != null)
            lblCompteurEtudiants.setText(etudiants.size() + " étudiant(s)");
        for (User e : etudiants)
            flowEtudiants.getChildren().add(creerCarte(e));
    }

    private void afficherStatistiquesEtudiants() {
        if (statsEtudiantsPanel == null) return;
        try {
            int totalEtudiants = dao.countStudents();
            int actifs = dao.countActiveStudents();
            int inactifs = dao.countInactiveStudents();
            
            statsEtudiantsPanel.getChildren().clear();
            
            String bgCard   = isDark ? "#1a1a2e" : "#ffffff";
            String textMain = isDark ? "#e2e8f0" : "#1e293b";
            String textSub  = isDark ? "#64748b"  : "#94a3b8";
            
            // Stat 1: Total Etudiants
            VBox stat1 = creerStatCard(
                "🎓",
                "Total Etudiants",
                String.valueOf(totalEtudiants),
                "#10b981",
                bgCard, textMain, textSub
            );
            
            // Stat 2: Actifs
            VBox stat2 = creerStatCard(
                "✅",
                "Etudiants Actifs",
                String.valueOf(actifs),
                "#22c55e",
                bgCard, textMain, textSub
            );
            
            // Stat 3: Inactifs
            VBox stat3 = creerStatCard(
                "❌",
                "Etudiants Inactifs",
                String.valueOf(inactifs),
                "#f87171",
                bgCard, textMain, textSub
            );
            
            statsEtudiantsPanel.getChildren().addAll(stat1, stat2, stat3);
            applyThemeToEtudiantsStats();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void applyThemeToEtudiantsStats() {
        if (statsEtudiantsPanel == null) return;
        String bgCard   = isDark ? "#1a1a2e" : "#ffffff";
        String border   = isDark ? "#2d2d4e" : "#e2e8f0";
        String textMain = isDark ? "#e2e8f0" : "#1e293b";
        
        for (javafx.scene.Node node : statsEtudiantsPanel.getChildren()) {
            if (node instanceof VBox vbox) {
                vbox.setStyle("-fx-background-color: " + bgCard + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 20;" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-width: 1;");
            }
        }
    }

    //  Cartes enseignants
    private void chargerTousEnseignants() {
        afficherCartesEnseignants(dao.findTeachers());
        afficherStatistiquesEnseignants();
    }

    private void afficherCartesEnseignants(List<User> enseignants) {
        if (flowEnseignants == null) return;
        flowEnseignants.getChildren().clear();
        if (lblCompteurEnseignants != null)
            lblCompteurEnseignants.setText(enseignants.size() + " enseignant(s)");
        for (User e : enseignants)
            flowEnseignants.getChildren().add(creerCarte(e));
    }

    private void afficherStatistiquesEnseignants() {
        if (statsEnseignantsPanel == null) return;
        try {
            int totalEnseignants = dao.countTeachers();
            int actifs = dao.countActiveTeachers();
            int inactifs = dao.countInactiveTeachers();
            
            statsEnseignantsPanel.getChildren().clear();
            
            String bgCard   = isDark ? "#1a1a2e" : "#ffffff";
            String textMain = isDark ? "#e2e8f0" : "#1e293b";
            String textSub  = isDark ? "#64748b"  : "#94a3b8";
            
            // Stat 1: Total Enseignants
            VBox stat1 = creerStatCard(
                "👨‍🏫",
                "Total Enseignants",
                String.valueOf(totalEnseignants),
                "#0ea5e9",
                bgCard, textMain, textSub
            );
            
            // Stat 2: Actifs
            VBox stat2 = creerStatCard(
                "✅",
                "Enseignants Actifs",
                String.valueOf(actifs),
                "#22c55e",
                bgCard, textMain, textSub
            );
            
            // Stat 3: Inactifs
            VBox stat3 = creerStatCard(
                "❌",
                "Enseignants Inactifs",
                String.valueOf(inactifs),
                "#f87171",
                bgCard, textMain, textSub
            );
            
            statsEnseignantsPanel.getChildren().addAll(stat1, stat2, stat3);
            applyThemeToEnseignantsStats();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void applyThemeToEnseignantsStats() {
        if (statsEnseignantsPanel == null) return;
        String bgCard   = isDark ? "#1a1a2e" : "#ffffff";
        String border   = isDark ? "#2d2d4e" : "#e2e8f0";
        String textMain = isDark ? "#e2e8f0" : "#1e293b";
        
        for (javafx.scene.Node node : statsEnseignantsPanel.getChildren()) {
            if (node instanceof VBox vbox) {
                vbox.setStyle("-fx-background-color: " + bgCard + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 20;" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-width: 1;");
            }
        }
    }

    private void afficherCartes(List<User> users) {
        flowCartes.getChildren().clear();
        if (lblCompteurUsers != null)
            lblCompteurUsers.setText(users.size() + " utilisateur(s)");
        for (User u : users)
            flowCartes.getChildren().add(creerCarte(u));
    }

    /**
     * Affiche les statistiques de risque globales dans le panneau des utilisateurs
     */
    private void afficherStatistiquesRisque() {
        if (riskStatsContainer == null) return;
        try {
            Map<String, Object> stats = riskDAO.getGlobalRiskStatistics();
            
            riskStatsContainer.getChildren().clear();
            
            String bgCard   = isDark ? "#1a1a2e" : "#ffffff";
            String textMain = isDark ? "#e2e8f0" : "#1e293b";
            String textSub  = isDark ? "#64748b"  : "#94a3b8";
            
            // Stat 1: Total Connexions
            VBox stat1 = creerStatCard(
                "👥",
                "Total Connexions",
                String.valueOf(stats.getOrDefault("totalLogins", 0)),
                "#7c3aed",
                bgCard, textMain, textSub
            );
            stat1.setOnMouseClicked(e -> afficherRapportStatistique("Total Connexions", stats));
            
            // Stat 2: Connexions Bloquées
            VBox stat2 = creerStatCard(
                "🚫",
                "Bloquées",
                String.valueOf(stats.getOrDefault("blockedLogins", 0)),
                "#ef4444",
                bgCard, textMain, textSub
            );
            stat2.setOnMouseClicked(e -> afficherRapportStatistique("Connexions Bloquées", stats));
            
            // Stat 3: Score de la Tentative
            double avgScore = (double) stats.getOrDefault("avgRiskScore", 0.0);
            String avgScoreStr = String.format("%.1f", avgScore);
            VBox stat3 = creerStatCard(
                "📊",
                "Score Tentative",
                avgScoreStr + "/100",
                "#f59e0b",
                bgCard, textMain, textSub
            );
            stat3.setOnMouseClicked(e -> afficherRapportStatistique("Score Tentative", stats));
            
            // Stat 4: Tentatives de Connexion Échouées
            VBox stat4 = creerStatCard(
                "❌",
                "Tentatives Échouées",
                String.valueOf(stats.getOrDefault("failedAttempts", 0)),
                "#10b981",
                bgCard, textMain, textSub
            );
            stat4.setOnMouseClicked(e -> afficherRapportStatistique("Tentatives Échouées", stats));
            
            // Stat 5: Connexions à Risque Élevé
            VBox stat5 = creerStatCard(
                "⚠️",
                "Risque Élevé",
                String.valueOf(stats.getOrDefault("highRiskCount", 0)),
                "#f87171",
                bgCard, textMain, textSub
            );
            stat5.setOnMouseClicked(e -> afficherRapportStatistique("Risque Élevé", stats));
            
            // Stat 6: Dernière Connexion
            String lastConnection = (String) stats.getOrDefault("lastConnectionTime", "N/A");
            VBox stat6 = creerStatCard(
                "🕐",
                "Dernière",
                lastConnection,
                "#0ea5e9",
                bgCard, textMain, textSub
            );
            stat6.setOnMouseClicked(e -> afficherRapportStatistique("Dernière Connexion", stats));
            
            riskStatsContainer.getChildren().addAll(stat1, stat2, stat3, stat4, stat5, stat6);
            
            // Appliquer le thème
            applyThemeToRiskStats();
            
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement des statistiques de risque: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Rafraîchit les statistiques de risque en temps réel
     */
    public void rafraichirStatistiquesRisque() {
        afficherStatistiquesRisque();
    }
    
    /**
     * Méthode statique pour rafraîchir les statistiques depuis n'importe où
     */
    public static void rafraichirStatistiquesGlobales() {
        if (instance != null) {
            instance.rafraichirStatistiquesRisque();
        }
    }
    
    /**
     * Affiche un rapport détaillé pour une statistique cliquée
     */
    private void afficherRapportStatistique(String nomStat, Map<String, Object> stats) {
        try {
            Stage reportStage = new Stage();
            reportStage.setTitle("Rapport - " + nomStat);
            reportStage.initModality(Modality.APPLICATION_MODAL);
            
            VBox reportContent = new VBox(15);
            reportContent.setPadding(new javafx.geometry.Insets(20));
            reportContent.setStyle(
                "-fx-background-color: " + (isDark ? "#0f0f1a" : "#f1f5f9") + ";"
            );
            
            // Titre du rapport
            Label lblTitre = new Label("📊 " + nomStat);
            lblTitre.setStyle(
                "-fx-font-size: 20; -fx-font-weight: bold;" +
                "-fx-text-fill: " + (isDark ? "#e2e8f0" : "#1e293b") + ";"
            );
            
            // Contenu du rapport selon le type de statistique
            VBox contenuRapport = new VBox(10);
            contenuRapport.setStyle(
                "-fx-background-color: " + (isDark ? "#1a1a2e" : "#ffffff") + ";" +
                "-fx-background-radius: 10; -fx-padding: 15;" +
                "-fx-border-color: " + (isDark ? "#2d2d4e" : "#e2e8f0") + ";" +
                "-fx-border-radius: 10; -fx-border-width: 1;"
            );
            
            String textMain = isDark ? "#e2e8f0" : "#1e293b";
            String textSub = isDark ? "#64748b" : "#94a3b8";
            
            switch (nomStat) {
                case "Total Connexions" -> {
                    int total = (int) stats.getOrDefault("totalLogins", 0);
                    int blocked = (int) stats.getOrDefault("blockedLogins", 0);
                    int successful = total - blocked;
                    
                    ajouterLigneRapport(contenuRapport, "Total des connexions", String.valueOf(total), textMain, textSub);
                    ajouterLigneRapport(contenuRapport, "Connexions réussies", String.valueOf(successful), "#10b981", textSub);
                    ajouterLigneRapport(contenuRapport, "Connexions bloquées", String.valueOf(blocked), "#ef4444", textSub);
                    
                    double pourcentageReussi = total > 0 ? (successful * 100.0 / total) : 0;
                    ajouterLigneRapport(contenuRapport, "Taux de réussite", String.format("%.1f%%", pourcentageReussi), "#7c3aed", textSub);
                }
                case "Connexions Bloquées" -> {
                    int blocked = (int) stats.getOrDefault("blockedLogins", 0);
                    int highRisk = (int) stats.getOrDefault("highRiskCount", 0);
                    
                    ajouterLigneRapport(contenuRapport, "Connexions bloquées", String.valueOf(blocked), "#ef4444", textSub);
                    ajouterLigneRapport(contenuRapport, "Connexions à risque élevé", String.valueOf(highRisk), "#f87171", textSub);
                    ajouterLigneRapport(contenuRapport, "Raison", "Score de risque trop élevé", textSub, textSub);
                }
                case "Score Tentative" -> {
                    double avgScore = (double) stats.getOrDefault("avgRiskScore", 0.0);
                    String scoreStr = String.format("%.1f", avgScore);
                    
                    ajouterLigneRapport(contenuRapport, "Score moyen", scoreStr + "/100", "#f59e0b", textSub);
                    
                    String niveau;
                    String couleur;
                    if (avgScore < 30) {
                        niveau = "Faible";
                        couleur = "#10b981";
                    } else if (avgScore < 60) {
                        niveau = "Moyen";
                        couleur = "#f59e0b";
                    } else {
                        niveau = "Élevé";
                        couleur = "#ef4444";
                    }
                    ajouterLigneRapport(contenuRapport, "Niveau de risque", niveau, couleur, textSub);
                }
                case "Tentatives Échouées" -> {
                    int failed = (int) stats.getOrDefault("failedAttempts", 0);
                    int total = (int) stats.getOrDefault("totalLogins", 0);
                    
                    ajouterLigneRapport(contenuRapport, "Tentatives échouées", String.valueOf(failed), "#ef4444", textSub);
                    ajouterLigneRapport(contenuRapport, "Total des tentatives", String.valueOf(total), textMain, textSub);
                    
                    double pourcentageEchec = total > 0 ? (failed * 100.0 / total) : 0;
                    ajouterLigneRapport(contenuRapport, "Taux d'échec", String.format("%.1f%%", pourcentageEchec), "#ef4444", textSub);
                }
                case "Risque Élevé" -> {
                    int highRisk = (int) stats.getOrDefault("highRiskCount", 0);
                    int total = (int) stats.getOrDefault("totalLogins", 0);
                    
                    ajouterLigneRapport(contenuRapport, "Connexions à risque élevé", String.valueOf(highRisk), "#f87171", textSub);
                    ajouterLigneRapport(contenuRapport, "Total des connexions", String.valueOf(total), textMain, textSub);
                    
                    double pourcentageRisque = total > 0 ? (highRisk * 100.0 / total) : 0;
                    ajouterLigneRapport(contenuRapport, "Pourcentage", String.format("%.1f%%", pourcentageRisque), "#f87171", textSub);
                }
                case "Dernière Connexion" -> {
                    String lastConnection = (String) stats.getOrDefault("lastConnectionTime", "N/A");
                    ajouterLigneRapport(contenuRapport, "Dernière connexion", lastConnection, textMain, textSub);
                    ajouterLigneRapport(contenuRapport, "Statut", "Mise à jour en temps réel", "#10b981", textSub);
                }
            }
            
            ScrollPane scrollRapport = new ScrollPane(contenuRapport);
            scrollRapport.setStyle("-fx-background: transparent; -fx-border-color: transparent;");
            scrollRapport.setFitToWidth(true);
            
            // Bouton fermer
            Button btnFermer = new Button("Fermer");
            btnFermer.setStyle(
                "-fx-background-color: #7c3aed; -fx-text-fill: white;" +
                "-fx-font-size: 13; -fx-padding: 10 20;" +
                "-fx-background-radius: 8; -fx-cursor: hand;"
            );
            btnFermer.setOnAction(e -> reportStage.close());
            
            HBox hboxBouton = new HBox();
            hboxBouton.setAlignment(Pos.CENTER_RIGHT);
            hboxBouton.getChildren().add(btnFermer);
            
            reportContent.getChildren().addAll(lblTitre, scrollRapport, hboxBouton);
            
            Scene scene = new Scene(reportContent, 500, 400);
            reportStage.setScene(scene);
            reportStage.show();
            
        } catch (Exception e) {
            System.err.println("Erreur lors de l'affichage du rapport: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Ajoute une ligne au rapport détaillé
     */
    private void ajouterLigneRapport(VBox parent, String label, String valeur, String couleurValeur, String textSub) {
        HBox ligne = new HBox(15);
        ligne.setAlignment(Pos.CENTER_LEFT);
        
        Label lblLabel = new Label(label + ":");
        lblLabel.setStyle(
            "-fx-font-size: 12; -fx-text-fill: " + textSub + ";"
        );
        lblLabel.setPrefWidth(150);
        
        Label lblValeur = new Label(valeur);
        lblValeur.setStyle(
            "-fx-font-size: 14; -fx-font-weight: bold;" +
            "-fx-text-fill: " + couleurValeur + ";"
        );
        
        ligne.getChildren().addAll(lblLabel, lblValeur);
        parent.getChildren().add(ligne);
    }

    /**
     * Crée une carte de statistique
     */
    private VBox creerStatCard(String emoji, String titre, String valeur, 
                               String couleur, String bgCard, String textMain, String textSub) {
        VBox card = new VBox(8);
        card.setPrefWidth(160);
        card.setMaxWidth(160);
        card.setStyle(
            "-fx-background-color: " + bgCard + ";" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 15;" +
            "-fx-border-color: " + couleur + ";" +
            "-fx-border-radius: 10;" +
            "-fx-border-width: 1;"
        );
        card.setAlignment(Pos.TOP_LEFT);
        
        Label lblEmoji = new Label(emoji);
        lblEmoji.setStyle("-fx-font-size: 24;");
        
        Label lblTitre = new Label(titre);
        lblTitre.setStyle(
            "-fx-font-size: 11;" +
            "-fx-text-fill: " + textSub + ";"
        );
        
        Label lblValeur = new Label(valeur);
        lblValeur.setStyle(
            "-fx-font-size: 18;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + couleur + ";"
        );
        lblValeur.setWrapText(true);
        
        card.getChildren().addAll(lblEmoji, lblTitre, lblValeur);
        return card;
    }

    /**
     * Applique le thème aux statistiques de risque
     */
    private void applyThemeToRiskStats() {
        String bgCard   = isDark ? "#1a1a2e" : "#ffffff";
        String textMain = isDark ? "#e2e8f0" : "#1e293b";
        String textSub  = isDark ? "#64748b"  : "#94a3b8";
        String borderColor = isDark ? "#2d2d4e" : "#e2e8f0";
        
        riskStatsPanel.setStyle(
            "-fx-background-color: " + bgCard + ";" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 20;" +
            "-fx-border-color: " + borderColor + ";" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1;"
        );
        
        lblRiskStatsTitle.setStyle(
            "-fx-font-size: 16;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + textMain + ";"
        );
        
        lblRiskStatsSub.setStyle(
            "-fx-font-size: 11;" +
            "-fx-text-fill: " + textSub + ";"
        );
    }

    private VBox creerCarte(User u) {
        String couleur, emoji;
        switch (u.getRoleNom() != null ? u.getRoleNom() : "") {
            case "Administrateur" -> { couleur = "#7c3aed"; emoji = "🛡️"; }
            case "Enseignant"     -> { couleur = "#0ea5e9"; emoji = "👨‍🏫"; }
            case "Etudiant"       -> { couleur = "#10b981"; emoji = "🎓"; }
            default               -> { couleur = "#64748b"; emoji = "👤"; }
        }

        String bgCard   = isDark ? "#1a1a2e" : "#ffffff";
        String textMain = isDark ? "#e2e8f0" : "#1e293b";
        String textSub  = isDark ? "#64748b"  : "#94a3b8";
        String sepColor = isDark ? "#2d2d4e"  : "#e2e8f0";

        VBox carte = new VBox(12);
        carte.setPrefWidth(220);
        carte.setMaxWidth(220);
        carte.setStyle(styleCarteNormal(couleur, bgCard));

        String initiales = "";
        if (u.getPrenom() != null && !u.getPrenom().isEmpty())
            initiales += u.getPrenom().substring(0, 1).toUpperCase();
        if (u.getNom() != null && !u.getNom().isEmpty())
            initiales += u.getNom().substring(0, 1).toUpperCase();

        StackPane avatar = new StackPane();
        avatar.setMinSize(56, 56);
        avatar.setMaxSize(56, 56);
        avatar.setStyle(
                "-fx-background-color: " + couleur + ";" +
                        "-fx-background-radius: 50;");
        Label lblInit = new Label(initiales);
        lblInit.setStyle(
                "-fx-font-size: 20; -fx-font-weight: bold;" +
                        "-fx-text-fill: white;");
        avatar.getChildren().add(lblInit);

        Label lblEmoji = new Label(emoji);
        lblEmoji.setStyle("-fx-font-size: 20;");

        HBox header = new HBox(10, avatar, lblEmoji);
        header.setAlignment(Pos.CENTER_LEFT);

        Label lblNom = new Label(u.getPrenom() + " " + u.getNom());
        lblNom.setStyle(
                "-fx-font-size: 14; -fx-font-weight: bold;" +
                        "-fx-text-fill: " + textMain + ";");
        lblNom.setWrapText(true);

        Label lblEmail = new Label(u.getEmail());
        lblEmail.setStyle(
                "-fx-font-size: 11; -fx-text-fill: " + textSub + ";");
        lblEmail.setWrapText(true);

        String tel = (u.getTelephone() != null && !u.getTelephone().isEmpty())
                ? u.getTelephone() : "Pas de téléphone";
        Label lblTel = new Label("📞 " + tel);
        lblTel.setStyle(
                "-fx-font-size: 11; -fx-text-fill: " + textSub + ";");

        Label lblRole = new Label(u.getRoleNom());
        lblRole.setStyle(
                "-fx-background-color: " + couleur + "22;" +
                        "-fx-text-fill: " + couleur + ";" +
                        "-fx-background-radius: 20; -fx-padding: 3 12;" +
                        "-fx-font-size: 11; -fx-font-weight: bold;");

        Label lblStatut = new Label(u.isActif() ? "● Actif" : "● Inactif");
        lblStatut.setStyle(
                "-fx-text-fill: " + (u.isActif() ? "#22c55e" : "#f87171") + ";" +
                        "-fx-font-size: 11; -fx-font-weight: bold;");

        HBox badges = new HBox(8, lblRole, lblStatut);
        badges.setAlignment(Pos.CENTER_LEFT);

        Region sep = new Region();
        sep.setStyle("-fx-background-color: " + sepColor + ";");
        sep.setPrefHeight(1);
        sep.setMaxWidth(Double.MAX_VALUE);

        Button btnMod = new Button("✏ Modifier");
        btnMod.setMaxWidth(Double.MAX_VALUE);
        btnMod.setStyle(
                "-fx-background-color: #2d1b69; -fx-text-fill: #a78bfa;" +
                        "-fx-background-radius: 7; -fx-padding: 7 0;" +
                        "-fx-font-size: 12; -fx-cursor: hand;");

        Button btnDel = new Button("🗑 Supprimer");
        btnDel.setMaxWidth(Double.MAX_VALUE);
        btnDel.setStyle(
                "-fx-background-color: #2d1b1b; -fx-text-fill: #f87171;" +
                        "-fx-background-radius: 7; -fx-padding: 7 0;" +
                        "-fx-font-size: 12; -fx-cursor: hand;");

        HBox btns = new HBox(8, btnMod, btnDel);
        HBox.setHgrow(btnMod, Priority.ALWAYS);
        HBox.setHgrow(btnDel, Priority.ALWAYS);

        btnMod.setOnAction(e -> ouvrirFormulaire(u));
        btnDel.setOnAction(e -> supprimerUser(u));

        // Restriction par rôle : seul l'Administrateur peut modifier/supprimer.
        // Pour les autres rôles (Enseignant, Etudiant, Parent) → lecture seule.
        String roleConnecte = SessionManager.getInstance().getRole();
        if (!"Administrateur".equals(roleConnecte)) {
            btnMod.setVisible(false); btnMod.setManaged(false);
            btnDel.setVisible(false); btnDel.setManaged(false);
        }

        final String c  = couleur;
        final String bg = bgCard;
        carte.setOnMouseEntered(e -> carte.setStyle(styleCarteHover(c)));
        carte.setOnMouseExited(e  -> carte.setStyle(styleCarteNormal(c, bg)));

        carte.getChildren().addAll(
                header, lblNom, lblEmail, lblTel, badges, sep, btns);
        return carte;
    }

    private String styleCarteNormal(String c, String bg) {
        return "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: 14; -fx-padding: 20;" +
                "-fx-border-color: " + c + ";" +
                "-fx-border-radius: 14; -fx-border-width: 1;" +
                "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.15),10,0,0,4);";
    }

    private String styleCarteHover(String c) {
        String bgHover = isDark ? "#1e1e38" : "#f0f4ff";
        return "-fx-background-color: " + bgHover + ";" +
                "-fx-background-radius: 14; -fx-padding: 20;" +
                "-fx-border-color: " + c + ";" +
                "-fx-border-radius: 14; -fx-border-width: 2;" +
                "-fx-effect: dropshadow(gaussian," + c + "66,20,0,0,0);";
    }

    //  Navigation
    @FXML private void handleMenuDashboard()   { afficherPage("dashboard"); }
    @FXML private void handleMenuUsers()       { afficherPage("users"); }
    @FXML private void handleMenuEtudiants()   { afficherPage("etudiants"); }
    @FXML private void handleMenuEnseignants() { afficherPage("enseignants"); }
    @FXML private void handleMenuClasses() {
        ouvrirModuleEmplois("classes");
    }

    @FXML private void handleMenuEmploiTemps() {
        ouvrirModuleEmplois("seances");
    }

    private void ouvrirModuleEmplois(String vueInitiale) {
        try {
            // Sauvegarder la root actuelle pour le retour
            javafx.scene.Parent currentRoot = rootPane.getScene().getRoot();

            // Charger le dashboard complet des Classes/Emplois (avec sa propre sidebar)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/MainView.fxml"));
            javafx.scene.Parent emploisRoot = loader.load();

            // Passer la référence du root actuel pour permettre le retour
            Edunova.Controller.Emplois.MainController emploisController = loader.getController();
            emploisController.setPreviousRoot(currentRoot);
            emploisController.setVueInitiale(vueInitiale);

            // Remplacer la scène entière par le dashboard Classes
            rootPane.getScene().setRoot(emploisRoot);

        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Erreur lors de l'ouverture des Classes : " + e.getMessage());
        }
    }
    @FXML private void handleMenuEvenement()   { ouvrirModuleEvenement(); }
    @FXML private void handleMenuCalendrier()  { ouvrirModuleEvenement(); }

    private void ouvrirModuleEvenement() {
        try {
            javafx.scene.Parent currentRoot = rootPane.getScene().getRoot();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/Dashboard_Event.fxml"));
            javafx.scene.Parent eventRoot = loader.load();
            Edunova.Controller.Event.DashboardController eventController = loader.getController();
            eventController.setPreviousRoot(currentRoot);
            rootPane.getScene().setRoot(eventRoot);
        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Erreur lors de l'ouverture des Événements : " + e.getMessage());
        }
    }
    @FXML private void handleMenuForum() {
        String role = SessionManager.getInstance().getRole();
        try {
            // Sauvegarder la root actuelle pour le retour
            javafx.scene.Parent currentRoot = rootPane.getScene().getRoot();

            if ("Administrateur".equals(role)) {
                // Admin → ForumAdmin.fxml (modération)
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/ForumAdmin.fxml"));
                javafx.scene.Parent forumRoot = loader.load();
                Edunova.Controller.Forum.ForumAdminController forumController = loader.getController();
                forumController.setPreviousRoot(currentRoot);
                rootPane.getScene().setRoot(forumRoot);
            } else {
                // Enseignant, Etudiant, Parent → ForumMembre.fxml
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/ForumMembre.fxml"));
                javafx.scene.Parent forumRoot = loader.load();
                Edunova.Controller.Forum.ForumMembreController forumController = loader.getController();
                forumController.setPreviousRoot(currentRoot);
                rootPane.getScene().setRoot(forumRoot);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Erreur lors de l'ouverture du Forum : " + e.getMessage());
        }
    }
    @FXML private void handleMenuNotes() {
        try {
            // Sauvegarder la root actuelle pour le retour
            javafx.scene.Parent currentRoot = rootPane.getScene().getRoot();

            // Charger le dashboard complet des Notes (avec sa propre sidebar)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/NoteDashboard.fxml"));
            javafx.scene.Parent noteRoot = loader.load();

            // Passer la référence du root actuel pour permettre le retour
            Edunova.Controller.Note.Dashboard noteController = loader.getController();
            noteController.setPreviousRoot(currentRoot);

            // Remplacer la scène entière par le dashboard Notes
            rootPane.getScene().setRoot(noteRoot);

        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Erreur lors de l'ouverture des Notes : " + e.getMessage());
        }
    }

    @FXML private void handleMenuCours() {
        // Pour l'étudiant : afficher directement Cours+Quiz dans le dashboard (vue intégrée)
        String role = SessionManager.getInstance().getRole();
        if ("Etudiant".equals(role)) {
            afficherPage("etudiants");
            return;
        }
        try {
            // Sauvegarder la root actuelle pour le retour
            javafx.scene.Parent currentRoot = rootPane.getScene().getRoot();

            // Charger le dashboard complet des Cours (avec sa propre sidebar)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Login/Main.fxml"));
            javafx.scene.Parent coursRoot = loader.load();

            // Passer la référence du root actuel pour permettre le retour
            Edunova.Controller.Cours.MainController coursController = loader.getController();
            coursController.setPreviousRoot(currentRoot);

            // Remplacer la scène entière par le dashboard Cours
            rootPane.getScene().setRoot(coursRoot);

        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Erreur lors de l'ouverture des Cours : " + e.getMessage());
        }
    }

    private void afficherPage(String page) {
        // Restaurer le centre original si on était sur Notes
        if (originalCenter != null) {
            rootPane.setCenter(originalCenter);
            originalCenter = null;
        }
        
        // Masquer toutes les pages (null-safe)
        if (pageDashboard != null) { pageDashboard.setVisible(false); pageDashboard.setManaged(false); }
        if (pageUsers != null) { pageUsers.setVisible(false); pageUsers.setManaged(false); }
        if (pageEtudiants != null) { pageEtudiants.setVisible(false); pageEtudiants.setManaged(false); }
        if (pageEnseignants != null) { pageEnseignants.setVisible(false); pageEnseignants.setManaged(false); }
        if (pageEvenement != null) { pageEvenement.setVisible(false); pageEvenement.setManaged(false); }
        if (pageCalendrier != null) { pageCalendrier.setVisible(false); pageCalendrier.setManaged(false); }
        if (pageForum != null) { pageForum.setVisible(false); pageForum.setManaged(false); }

        String textMenu  = isDark ? D_TEXT_MENU : L_TEXT_MENU;
        String styleNormal =
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + textMenu + ";" +
                        "-fx-font-size: 13; -fx-background-radius: 8;" +
                        "-fx-padding: 11 15; -fx-alignment: CENTER_LEFT;" +
                        "-fx-cursor: hand;";
        String styleActif =
                "-fx-background-color: #7c3aed; -fx-text-fill: white;" +
                        "-fx-font-size: 13; -fx-background-radius: 8;" +
                        "-fx-padding: 11 15; -fx-alignment: CENTER_LEFT;" +
                        "-fx-cursor: hand;";

        for (Button b : new Button[]{
                btnMenuDashboard, btnMenuUsers, btnMenuEtudiants,
                btnMenuEnseignants, btnMenuClasses, btnMenuEvenement, btnMenuForum}) {
            if (b != null) b.setStyle(styleNormal);
        }

        switch (page) {
            case "dashboard" -> {
                if (pageDashboard != null) { pageDashboard.setVisible(true); pageDashboard.setManaged(true); }
                if (lblPageTitre != null) lblPageTitre.setText("Tableau de bord");
                if (btnMenuDashboard != null) btnMenuDashboard.setStyle(styleActif);
                chargerStatistiques();
            }
            case "users" -> {
                if (pageUsers != null) { pageUsers.setVisible(true); pageUsers.setManaged(true); }
                if (lblPageTitre != null) lblPageTitre.setText("Utilisateurs");
                if (btnMenuUsers != null) btnMenuUsers.setStyle(styleActif);
                chargerTousUsers();
            }
            case "etudiants" -> {
                if (pageEtudiants != null) { pageEtudiants.setVisible(true); pageEtudiants.setManaged(true); }
                if (lblPageTitre != null) lblPageTitre.setText("Espace Étudiant");
                if (btnMenuEtudiants != null) btnMenuEtudiants.setStyle(styleActif);
                chargerTousEtudiants();
            }
            case "enseignants" -> {
                if (pageEnseignants != null) { pageEnseignants.setVisible(true); pageEnseignants.setManaged(true); }
                if (lblPageTitre != null) lblPageTitre.setText("Espace Enseignant");
                if (btnMenuEnseignants != null) btnMenuEnseignants.setStyle(styleActif);
                chargerTousEnseignants();
            }
            case "calendrier" -> {
                if (pageCalendrier != null) { pageCalendrier.setVisible(true); pageCalendrier.setManaged(true); }
                if (lblPageTitre != null) lblPageTitre.setText("Événements");
                if (btnMenuCalendrier != null) btnMenuCalendrier.setStyle(styleActif);
            }
            case "forum" -> {
                if (pageForum != null) { pageForum.setVisible(true); pageForum.setManaged(true); }
                if (lblPageTitre != null) lblPageTitre.setText("Forum");
                if (btnMenuForum != null) btnMenuForum.setStyle(styleActif);
            }
        }
    }

    //  Formulaire
    @FXML
    private void handleAjouterUser() { ouvrirFormulaire(null); }

    private void ouvrirFormulaire(User userAModifier) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/Fxml/Login/user_form.fxml"));
            Stage stage = new Stage();
            stage.setTitle(userAModifier == null
                    ? "Ajouter un utilisateur"
                    : "Modifier l'utilisateur");
            stage.setScene(new Scene(loader.load()));
            stage.setResizable(false);
            stage.initModality(Modality.APPLICATION_MODAL);

            UserFormController ctrl = loader.getController();
            if (userAModifier == null) ctrl.configurerAjout();
            else                       ctrl.configurerModification(userAModifier);

            ctrl.setOnSauvegardeCallback(() -> {
                chargerTousUsers();
                chargerStatistiques();
            });
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    //  Supprimer
    private void supprimerUser(User u) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.setContentText(
                "Supprimer " + u.getPrenom() + " " + u.getNom() + " ?");
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                if (dao.delete(u.getId())) {
                    chargerTousUsers();
                    chargerStatistiques();
                } else {
                    showInfo("Échec de la suppression.");
                }
            }
        });
    }

    //  Recherche Users
    @FXML
    private void handleRecherche() {
        String kw = txtRecherche.getText().trim();
        if (kw.isEmpty()) { afficherCartes(dao.findAll()); return; }
        afficherCartes(dao.search(kw));
    }

    @FXML
    private void handleActualiser() {
        txtRecherche.clear();
        chargerTousUsers();
    }

    //  Recherche Étudiants
    @FXML
    private void handleRechercheEtudiants() {
        if (txtRechercheEtudiants == null) return;
        String kw = txtRechercheEtudiants.getText().trim();
        if (kw.isEmpty()) { afficherCartesEtudiants(dao.findStudents()); return; }
        List<User> filtered = dao.findStudents().stream()
                .filter(u -> (u.getNom() + " " + u.getPrenom() + " " + u.getEmail())
                        .toLowerCase().contains(kw.toLowerCase()))
                .collect(java.util.stream.Collectors.toList());
        afficherCartesEtudiants(filtered);
    }

    @FXML
    private void handleActualiserEtudiants() {
        if (txtRechercheEtudiants != null) txtRechercheEtudiants.clear();
        chargerTousEtudiants();
    }

    //  Recherche Enseignants
    @FXML
    private void handleRechercheEnseignants() {
        if (txtRechercheEnseignants == null) return;
        String kw = txtRechercheEnseignants.getText().trim();
        if (kw.isEmpty()) { afficherCartesEnseignants(dao.findTeachers()); return; }
        List<User> filtered = dao.findTeachers().stream()
                .filter(u -> (u.getNom() + " " + u.getPrenom() + " " + u.getEmail())
                        .toLowerCase().contains(kw.toLowerCase()))
                .collect(java.util.stream.Collectors.toList());
        afficherCartesEnseignants(filtered);
    }

    @FXML
    private void handleActualiserEnseignants() {
        if (txtRechercheEnseignants != null) txtRechercheEnseignants.clear();
        chargerTousEnseignants();
    }

    //  Déconnexion
    @FXML
    private void handleDeconnexion() {
        SessionManager.getInstance().clear();
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/Fxml/Login/login.fxml"));
            Stage stage = new Stage();
            stage.setTitle("EduNova - Connexion");
            stage.setScene(new Scene(loader.load()));
            stage.show();
            ((Stage) lblPageTitre.getScene().getWindow()).close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}