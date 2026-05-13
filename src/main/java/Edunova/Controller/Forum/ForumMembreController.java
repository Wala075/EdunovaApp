package Edunova.Controller.Forum;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import Edunova.Entities.ChatMessage;
import Edunova.Services.Forum.*;
import Edunova.Utils.Forum.AlertHelper;
import Edunova.Utils.Forum.SessionManager;
import Edunova.Utils.Forum.SceneManager;
import Edunova.Utils.Forum.ThemeManager;
import Edunova.Utils.Forum.User;
import Edunova.Entities.ForumPost;
import Edunova.Entities.Comment;
import Edunova.Entities.Notification;

public class ForumMembreController implements Initializable {

    // ── Sidebar gauche ──
    @FXML private Label    lbInitiales;
    @FXML private Label    lbNomUser;
    @FXML private Label    lbRoleUser;
    @FXML private Label    lbNbMesPosts;
    @FXML private Label    lbBadgeReputation;
    @FXML private Label    lbPointsReputation;
    @FXML private Button   btnTheme;
    @FXML private Label    lbBadge;
    @FXML private VBox     vbMesPosts;

    // ── Centre ──
    @FXML private VBox       vbFil;
    @FXML private ScrollPane spFil;
    @FXML private TextField  tfTitre;
    @FXML private TextArea   taContenu;
    @FXML private TextField  tfPhotoPath;
    @FXML private Label      lbFeedback;
    @FXML private TextField  tfRecherche;
    @FXML private Label      lbInitialesPost;
    @FXML private VBox       panelContenu;
    @FXML private VBox       panelNouveauPost;

    // ── Sidebar droite — Chat ──
    @FXML private VBox       vbUsers;
    @FXML private ScrollPane spUsers;
    @FXML private TextField  tfRechercheUser;
    @FXML private Label      lbChatBadge;
    @FXML private VBox       panelConversation;
    @FXML private VBox       chatPlaceholder;
    @FXML private Label      lbChatAvatar;
    @FXML private Label      lbChatNom;
    @FXML private Label      lbChatStatut;
    @FXML private VBox       vbMessages;
    @FXML private ScrollPane spMessages;
    @FXML private TextField  tfMessage;

    // ── Services ──
    private final ForumService        forumService        = new ForumService();
    private final ReputationService   reputationService   = new ReputationService();
    private final SignalementService  signalementService  = new SignalementService();
    private final NotificationService notificationService = new NotificationService();
    private final TranslationService  translationService  = new TranslationService();
    private final ModerationService   moderationService   = new ModerationService();
    private final LikeService         likeService         = new LikeService();
    private final CommentService      commentService      = new CommentService();
    private final CommentLikeService  commentLikeService  = new CommentLikeService();
    private final UserService         userService         = new UserService();
    private final ChatService         chatService         = new ChatService();

    // ── State ──
    private User   moi;
    private String photoChoisie;
    private final java.util.Map<Integer, String> reactionMap = new java.util.HashMap<>();
    private static final int PAGE_SIZE = 5;
    private int currentPage    = 0;
    private int totalApprouves = 0;

    // Chat state
    private int    chatPartnerId   = -1;
    private String chatPartnerNom  = "";
    private List<ChatService.UserPresence> allUsers;
    private ScheduledExecutorService scheduler;

    private javafx.scene.Parent previousRoot;
    public void setPreviousRoot(javafx.scene.Parent root) { this.previousRoot = root; }

    // ══════════════════════════════════════════════════════════
    // INITIALISATION
    // ══════════════════════════════════════════════════════════
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        moi = SessionManager.getCurrentUser();
        if (moi == null) {
            Platform.runLater(() -> {
                Stage stage = (Stage) vbFil.getScene().getWindow();
                SceneManager.naviguer("login.fxml", stage, "EduNova");
            });
            return;
        }
        lbInitiales.setText(moi.getInitiales());
        lbNomUser.setText(moi.getNomComplet());
        lbRoleUser.setText(capitalize(moi.getRole()));
        if (lbInitialesPost != null) lbInitialesPost.setText(moi.getInitiales());
        lbFeedback.setText("");

        chargerFil();
        chargerMesPosts();
        chargerReputation();
        chargerNotifications();
        chargerUtilisateurs();

        // Marquer présence en ligne
        chatService.updatePresence(moi.getId());

        // Recherche utilisateur en temps réel
        if (tfRechercheUser != null) {
            tfRechercheUser.textProperty().addListener((obs, old, val) -> filtrerUtilisateurs(val));
        }

        // Polling toutes les 10s : présence + notifications + messages non lus
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "forum-poll");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(() -> {
            chatService.updatePresence(moi.getId());
            Platform.runLater(() -> {
                chargerNotifications();
                majChatBadge();
                if (chatPartnerId > 0) rafraichirMessages();
                else chargerUtilisateurs();
            });
        }, 10, 10, TimeUnit.SECONDS);

        Platform.runLater(() -> {
            ThemeManager.appliquer(vbFil.getScene());
            majBoutonTheme();
        });
    }

    // ══════════════════════════════════════════════════════════
    // FORUM — FIL DE POSTS
    // ══════════════════════════════════════════════════════════
    @FXML private void rechercher() {
        String kw = tfRecherche.getText().trim();
        try {
            List<ForumPost> res = kw.isEmpty() ? forumService.getApprouves() : forumService.rechercherApprouves(kw);
            afficherFil(res);
        } catch (Exception e) { AlertHelper.erreur("Recherche", e.getMessage()); }
    }

    @FXML private void resetRecherche() { tfRecherche.clear(); chargerFil(); }

    @FXML private void ouvrirFormulairePost() {
        if (panelContenu != null) { panelContenu.setVisible(true); panelContenu.setManaged(true); }
        if (tfTitre != null) tfTitre.requestFocus();
    }

    @FXML private void annulerPost() {
        if (panelContenu != null) {
            panelContenu.setVisible(false); panelContenu.setManaged(false);
            panelContenu.getChildren().removeIf(n -> "photo-preview".equals(n.getUserData()));
        }
        if (tfTitre    != null) tfTitre.clear();
        if (taContenu  != null) taContenu.clear();
        if (tfPhotoPath != null) tfPhotoPath.clear();
        if (lbFeedback != null) lbFeedback.setText("");
        photoChoisie = null;
    }

    @FXML private void choisirPhoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une image");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images","*.png","*.jpg","*.jpeg","*.gif"));
        File f = fc.showOpenDialog(tfTitre.getScene().getWindow());
        if (f != null) {
            photoChoisie = f.getAbsolutePath();
            tfPhotoPath.setText(f.getName());
            afficherPreviewPhoto(f);
        }
    }

    private void afficherPreviewPhoto(File f) {
        if (panelContenu == null) return;
        panelContenu.getChildren().removeIf(n -> "photo-preview".equals(n.getUserData()));
        try {
            ImageView iv = new ImageView(new Image(f.toURI().toString()));
            iv.setFitWidth(260); iv.setPreserveRatio(true);
            iv.setUserData("photo-preview");
            Button btnRetirer = new Button("✕ Retirer");
            btnRetirer.setStyle("-fx-background-color:transparent;-fx-text-fill:#ef4444;-fx-font-size:11px;-fx-cursor:hand;-fx-border-color:#fecaca;-fx-border-radius:6px;-fx-background-radius:6px;-fx-padding:2 8;");
            btnRetirer.setOnAction(e -> { panelContenu.getChildren().removeIf(n -> "photo-preview".equals(n.getUserData())); tfPhotoPath.clear(); photoChoisie = null; });
            VBox previewBox = new VBox(4, iv, btnRetirer);
            previewBox.setUserData("photo-preview");
            previewBox.setAlignment(Pos.TOP_LEFT);
            int idx = panelContenu.getChildren().indexOf(lbFeedback);
            if (idx >= 0) panelContenu.getChildren().add(idx, previewBox);
            else          panelContenu.getChildren().add(previewBox);
        } catch (Exception ignored) {}
    }

    @FXML private void publier() {
        String titre   = tfTitre.getText().trim();
        String contenu = taContenu.getText().trim();
        if (titre.isEmpty() || contenu.isEmpty()) { feedback("Titre et contenu obligatoires.", false); return; }
        feedback("🤖 Analyse du contenu en cours...", true);
        Thread thread = new Thread(() -> {
            try {
                ModerationService.ResultatModeration mod = moderationService.moderer(titre, contenu);
                Platform.runLater(() -> {
                    if (!mod.isOk()) { feedback(mod.getIcone() + " Publication refusée : " + mod.explication, false); return; }
                    try {
                        ForumPost p = new ForumPost(titre, contenu, photoChoisie, moi.getId(), moi.getNomComplet(), moi.getRole());
                        forumService.soumettre(p);
                        feedback("✅ Post soumis ! En attente de validation par l'admin.", true);
                        tfTitre.clear(); taContenu.clear(); tfPhotoPath.clear(); photoChoisie = null;
                        annulerPost(); chargerMesPosts();
                    } catch (Exception ex) { feedback("Erreur : " + ex.getMessage(), false); }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> feedback("⚠ Service IA indisponible : " + ex.getMessage(), false));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void chargerFil() {
        currentPage = 0;
        vbFil.getChildren().clear();
        try {
            totalApprouves = forumService.compterApprouves();
            List<ForumPost> posts = forumService.getApprouvesPagines(0, PAGE_SIZE);
            if (posts.isEmpty()) {
                Label empty = new Label("Aucun post pour le moment.");
                empty.setStyle("-fx-text-fill:#9ca3af;-fx-font-size:14px;");
                empty.setPadding(new Insets(40));
                vbFil.getChildren().add(empty);
            } else {
                for (ForumPost p : posts) vbFil.getChildren().add(creerCartePost(p));
                if (totalApprouves > PAGE_SIZE) vbFil.getChildren().add(creerBoutonChargerPlus());
            }
        } catch (Exception e) { AlertHelper.erreur("Chargement", e.getMessage()); }
    }

    private void chargerPageSuivante() {
        currentPage++;
        try {
            List<ForumPost> posts = forumService.getApprouvesPagines(currentPage, PAGE_SIZE);
            if (!vbFil.getChildren().isEmpty()) vbFil.getChildren().remove(vbFil.getChildren().size() - 1);
            for (ForumPost p : posts) vbFil.getChildren().add(creerCartePost(p));
            if ((currentPage + 1) * PAGE_SIZE < totalApprouves) vbFil.getChildren().add(creerBoutonChargerPlus());
        } catch (Exception e) { AlertHelper.erreur("Chargement", e.getMessage()); }
    }

    private javafx.scene.Node creerBoutonChargerPlus() {
        Button btn = new Button("Charger plus de posts ↓");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color:white;-fx-text-fill:#7c3aed;-fx-font-size:13px;-fx-font-weight:600;-fx-background-radius:12px;-fx-border-color:#e5e7eb;-fx-border-radius:12px;-fx-border-width:1px;-fx-cursor:hand;-fx-padding:12 0;");
        btn.setOnAction(e -> chargerPageSuivante());
        return btn;
    }

    private void afficherFil(List<ForumPost> posts) {
        vbFil.getChildren().clear();
        if (posts.isEmpty()) {
            Label empty = new Label("Aucun post trouvé.");
            empty.setStyle("-fx-text-fill:#9ca3af;-fx-font-size:14px;");
            empty.setPadding(new Insets(40));
            vbFil.getChildren().add(empty);
            return;
        }
        for (ForumPost p : posts) vbFil.getChildren().add(creerCartePost(p));
    }

    private VBox creerCartePost(ForumPost p) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color:white;-fx-background-radius:16px;-fx-border-color:#e5e7eb;-fx-border-radius:16px;-fx-border-width:1px;");
        card.setPadding(new Insets(18, 20, 14, 20));
        card.setMaxWidth(Double.MAX_VALUE);

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        Label avatar = new Label(p.getInitiales());
        avatar.setStyle("-fx-background-color:" + roleColor(p.getAuteurRole()) + ";-fx-text-fill:white;-fx-font-weight:700;-fx-font-size:14px;-fx-background-radius:50%;-fx-min-width:44px;-fx-min-height:44px;-fx-pref-width:44px;-fx-pref-height:44px;-fx-alignment:center;-fx-cursor:hand;");
        avatar.setOnMouseClicked(e -> afficherProfilUtilisateur(p.getAuteurId(), p.getAuteurNom(), p.getAuteurRole()));
        VBox infos = new VBox(2);
        Label nomLabel = new Label(p.getAuteurNom());
        nomLabel.setStyle("-fx-font-weight:700;-fx-font-size:14px;-fx-text-fill:#1f2937;");
        Label roleDate = new Label(p.getRoleIcon() + " " + capitalize(p.getAuteurRole()) + "  •  " + p.getDateFormatee());
        roleDate.setStyle("-fx-font-size:11px;-fx-text-fill:#9ca3af;");
        infos.getChildren().addAll(nomLabel, roleDate);
        header.getChildren().addAll(avatar, infos);

        Label titre = new Label(p.getTitre());
        titre.setStyle("-fx-font-size:16px;-fx-font-weight:700;-fx-text-fill:#0f1419;");
        titre.setWrapText(true);

        Label contenu = new Label(p.getContenu());
        contenu.setStyle("-fx-font-size:13px;-fx-text-fill:#374151;-fx-line-spacing:4;");
        contenu.setWrapText(true);
        contenu.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(header, titre, contenu);

        if (p.getPhotoPath() != null && !p.getPhotoPath().isBlank()) {
            File f = new File(p.getPhotoPath());
            if (f.exists()) {
                try {
                    ImageView iv = new ImageView(new Image(f.toURI().toString()));
                    iv.setFitWidth(500); iv.setPreserveRatio(true);
                    card.getChildren().add(iv);
                } catch (Exception ignored) {}
            }
        }

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color:#f3f4f6;");
        card.getChildren().add(sep);

        try {
            int     nbLikes    = likeService.countLikes(p.getId());
            boolean jaime      = likeService.hasLiked(p.getId(), moi.getId());
            int     nbComments = commentService.countComments(p.getId());

            String[][] reactions = {
                {"👍","J'aime","#1877f2","white","#e7f0fd"},
                {"❤","J'adore","#f33e58","white","#fde8ec"},
                {"😂","Haha","#f7b928","#7a5c00","#fef9e7"},
                {"😮","Wow","#f7b928","#7a5c00","#fef9e7"},
                {"😢","Triste","#6eb5f5","white","#e8f4fd"},
                {"😡","Grrr","#e9710f","white","#fef0e6"},
            };

            String curEmoji = jaime ? reactionMap.getOrDefault(p.getId(), "👍") : null;
            String curLabel = curEmoji == null ? "J'aime" : reactionLabel(curEmoji, reactions);
            String curColor = curEmoji == null ? "#6b7280" : reactionColor(curEmoji, reactions);
            String curBg    = curEmoji == null ? "#f9fafb" : reactionBg(curEmoji, reactions);

            Button btnReact = new Button((curEmoji != null ? curEmoji + " " : "👍 ") + curLabel + "  " + nbLikes);
            btnReact.setStyle("-fx-background-color:" + curBg + ";-fx-text-fill:" + curColor + ";-fx-font-size:13px;-fx-font-weight:600;-fx-background-radius:20px;-fx-border-color:#e5e7eb;-fx-border-radius:20px;-fx-cursor:hand;-fx-padding:6 16;");

            HBox emojiPopup = new HBox(6);
            emojiPopup.setAlignment(Pos.CENTER_LEFT);
            emojiPopup.setStyle("-fx-background-color:white;-fx-background-radius:30px;-fx-border-color:#e5e7eb;-fx-border-radius:30px;-fx-border-width:1px;-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.22),14,0,0,4);-fx-padding:8 12;");
            emojiPopup.setVisible(false); emojiPopup.setManaged(false);

            for (String[] r : reactions) {
                final String emoji = r[0], label = r[1], circleBg = r[2], txtColor = r[3], activeBg = r[4];
                Label circle = new Label(emoji);
                circle.setStyle("-fx-background-color:" + circleBg + ";-fx-text-fill:" + txtColor + ";-fx-font-size:18px;-fx-background-radius:50%;-fx-min-width:40px;-fx-min-height:40px;-fx-pref-width:40px;-fx-pref-height:40px;-fx-alignment:center;-fx-cursor:hand;-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.15),4,0,0,2);");
                Tooltip.install(circle, new Tooltip(label));
                circle.setOnMouseEntered(ev -> circle.setStyle("-fx-background-color:" + circleBg + ";-fx-text-fill:" + txtColor + ";-fx-font-size:22px;-fx-background-radius:50%;-fx-min-width:46px;-fx-min-height:46px;-fx-pref-width:46px;-fx-pref-height:46px;-fx-alignment:center;-fx-cursor:hand;"));
                circle.setOnMouseExited(ev  -> circle.setStyle("-fx-background-color:" + circleBg + ";-fx-text-fill:" + txtColor + ";-fx-font-size:18px;-fx-background-radius:50%;-fx-min-width:40px;-fx-min-height:40px;-fx-pref-width:40px;-fx-pref-height:40px;-fx-alignment:center;-fx-cursor:hand;"));
                circle.setOnMouseClicked(ev -> {
                    emojiPopup.setVisible(false); emojiPopup.setManaged(false);
                    try {
                        boolean nowLiked = likeService.hasLiked(p.getId(), moi.getId());
                        if (!nowLiked) {
                            likeService.like(p.getId(), moi.getId());
                            // Notifier l'auteur si ce n'est pas soi-même
                            if (p.getAuteurId() != moi.getId())
                                notificationService.notifierLike(p.getAuteurId(), moi.getNomComplet(), p.getTitre());
                        }
                        reactionMap.put(p.getId(), emoji);
                        int nb = likeService.countLikes(p.getId());
                        btnReact.setText(emoji + " " + label + "  " + nb);
                        btnReact.setStyle("-fx-background-color:" + activeBg + ";-fx-text-fill:" + circleBg + ";-fx-font-size:13px;-fx-font-weight:700;-fx-background-radius:20px;-fx-border-color:" + activeBg + ";-fx-border-radius:20px;-fx-cursor:hand;-fx-padding:6 16;");
                        chargerReputation();
                    } catch (Exception ex) { AlertHelper.erreur("Réaction", ex.getMessage()); }
                });
                emojiPopup.getChildren().add(circle);
            }

            btnReact.setOnMouseEntered(ev -> { emojiPopup.setVisible(true); emojiPopup.setManaged(true); });
            emojiPopup.setOnMouseExited(ev -> { emojiPopup.setVisible(false); emojiPopup.setManaged(false); });

            btnReact.setOnAction(ev -> {
                try {
                    boolean liked = likeService.toggleLike(p.getId(), moi.getId());
                    int nb = likeService.countLikes(p.getId());
                    if (liked) {
                        if (p.getAuteurId() != moi.getId())
                            notificationService.notifierLike(p.getAuteurId(), moi.getNomComplet(), p.getTitre());
                        String em = reactionMap.getOrDefault(p.getId(), "👍");
                        btnReact.setText(em + " " + reactionLabel(em, reactions) + "  " + nb);
                        btnReact.setStyle("-fx-background-color:" + reactionBg(em, reactions) + ";-fx-text-fill:" + reactionColor(em, reactions) + ";-fx-font-size:13px;-fx-font-weight:700;-fx-background-radius:20px;-fx-border-color:" + reactionBg(em, reactions) + ";-fx-border-radius:20px;-fx-cursor:hand;-fx-padding:6 16;");
                    } else {
                        reactionMap.remove(p.getId());
                        btnReact.setText("👍 J'aime  " + nb);
                        btnReact.setStyle("-fx-background-color:#f9fafb;-fx-text-fill:#6b7280;-fx-font-size:13px;-fx-font-weight:600;-fx-background-radius:20px;-fx-border-color:#e5e7eb;-fx-border-radius:20px;-fx-cursor:hand;-fx-padding:6 16;");
                    }
                    chargerReputation();
                } catch (Exception ex) { AlertHelper.erreur("Like", ex.getMessage()); }
            });

            VBox sectionComments = new VBox(8);
            sectionComments.setVisible(false); sectionComments.setManaged(false);
            sectionComments.setPadding(new Insets(8, 0, 0, 0));

            Button btnComment = new Button("💬 " + nbComments + " Commentaire" + (nbComments > 1 ? "s" : ""));
            btnComment.setStyle("-fx-background-color:#f9fafb;-fx-text-fill:#6b7280;-fx-font-size:12px;-fx-font-weight:600;-fx-background-radius:20px;-fx-border-color:#e5e7eb;-fx-border-radius:20px;-fx-cursor:hand;-fx-padding:6 14;");

            VBox reactionWrapper = new VBox(0, emojiPopup);
            reactionWrapper.setAlignment(Pos.BOTTOM_LEFT);

            HBox actionBar = new HBox(10, btnReact, btnComment);
            actionBar.setAlignment(Pos.CENTER_LEFT);

            btnComment.setOnAction(e -> {
                boolean show = !sectionComments.isVisible();
                sectionComments.setVisible(show); sectionComments.setManaged(show);
                if (show) chargerCommentaires(sectionComments, p, btnComment);
            });

            if (moi.getId() != p.getAuteurId()) {
                try {
                    boolean dejaSignale = signalementService.aDejaSignale(p.getId(), moi.getId());
                    Button btnSignaler = new Button(dejaSignale ? "🚩 Signalé" : "🚩 Signaler");
                    btnSignaler.setStyle("-fx-background-color:transparent;-fx-text-fill:" + (dejaSignale ? "#ef4444" : "#9ca3af") + ";-fx-font-size:11px;-fx-cursor:hand;-fx-border-color:" + (dejaSignale ? "#fecaca" : "#e5e7eb") + ";-fx-border-radius:20px;-fx-background-radius:20px;-fx-padding:5 12;");
                    if (dejaSignale) btnSignaler.setDisable(true);
                    actionBar.getChildren().add(btnSignaler);
                    btnSignaler.setOnAction(e -> {
                        ChoiceDialog<String> dialog = new ChoiceDialog<>("Contenu inapproprié","Contenu inapproprié","Spam ou publicité","Harcèlement ou insulte","Désinformation","Autre");
                        dialog.setTitle("Signaler ce post"); dialog.setHeaderText("Pourquoi signalez-vous ce post ?"); dialog.setContentText("Raison :");
                        dialog.showAndWait().ifPresent(raison -> {
                            try {
                                if (signalementService.signaler(p.getId(), moi.getId(), raison)) {
                                    btnSignaler.setText("🚩 Signalé");
                                    btnSignaler.setStyle("-fx-background-color:transparent;-fx-text-fill:#ef4444;-fx-font-size:11px;-fx-border-color:#fecaca;-fx-border-radius:20px;-fx-background-radius:20px;-fx-padding:5 12;");
                                    btnSignaler.setDisable(true);
                                    AlertHelper.info("Signalement envoyé","Merci. L'administrateur examinera ce post.");
                                }
                            } catch (Exception ex) { AlertHelper.erreur("Erreur", ex.getMessage()); }
                        });
                    });
                } catch (Exception ignored) {}

                Button btnShare = new Button("↗ Partager");
                btnShare.setStyle("-fx-background-color:#f9fafb;-fx-text-fill:#6b7280;-fx-font-size:12px;-fx-font-weight:600;-fx-background-radius:20px;-fx-border-color:#e5e7eb;-fx-border-radius:20px;-fx-cursor:hand;-fx-padding:6 14;");
                actionBar.getChildren().add(btnShare);
                btnShare.setOnAction(e -> {
                    if (!AlertHelper.confirmer("Partager","Republier le post de " + p.getAuteurNom() + " ?")) return;
                    try {
                        forumService.soumettre(new ForumPost("🔁 " + p.getTitre(),"Partage depuis le post de " + p.getAuteurNom() + " :\n\n" + p.getContenu(),p.getPhotoPath(),moi.getId(),moi.getNomComplet(),moi.getRole()));
                        btnShare.setText("✅ Partagé !"); btnShare.setDisable(true); chargerMesPosts();
                    } catch (Exception ex) { AlertHelper.erreur("Partage", ex.getMessage()); }
                });
            }

            // Bouton Traduire
            Button btnTraduire = new Button("🌐 Traduire");
            btnTraduire.setStyle("-fx-background-color:#f9fafb;-fx-text-fill:#6b7280;-fx-font-size:12px;-fx-font-weight:600;-fx-background-radius:20px;-fx-border-color:#e5e7eb;-fx-border-radius:20px;-fx-cursor:hand;-fx-padding:6 14;");
            VBox panelTrad = new VBox(8); panelTrad.setVisible(false); panelTrad.setManaged(false); panelTrad.setPadding(new Insets(10,0,0,0));
            ComboBox<String> cbLangue = new ComboBox<>(); cbLangue.getItems().addAll("Français 🇫🇷","عربي 🇹🇳","English 🇬🇧"); cbLangue.setValue("Français 🇫🇷");
            Button btnLancer = new Button("Traduire"); btnLancer.setStyle("-fx-background-color:#1f2937;-fx-text-fill:white;-fx-font-size:12px;-fx-font-weight:600;-fx-background-radius:8px;-fx-cursor:hand;-fx-padding:5 14;");
            HBox langRow = new HBox(8, cbLangue, btnLancer); langRow.setAlignment(Pos.CENTER_LEFT);
            Label lbTraduit = new Label(); lbTraduit.setWrapText(true); lbTraduit.setStyle("-fx-font-size:13px;-fx-text-fill:#1f2937;-fx-background-color:#f5f3ff;-fx-background-radius:10px;-fx-padding:10 12;"); lbTraduit.setVisible(false); lbTraduit.setManaged(false); lbTraduit.setMaxWidth(Double.MAX_VALUE);
            panelTrad.getChildren().addAll(langRow, lbTraduit);
            actionBar.getChildren().add(btnTraduire);
            btnTraduire.setOnAction(e -> { boolean show = !panelTrad.isVisible(); panelTrad.setVisible(show); panelTrad.setManaged(show); });
            btnLancer.setOnAction(e -> {
                String choix = cbLangue.getValue();
                TranslationService.Langue langue = choix.startsWith("عربي") ? TranslationService.Langue.ARABE : choix.startsWith("English") ? TranslationService.Langue.ANGLAIS : TranslationService.Langue.FRANCAIS;
                btnLancer.setText("..."); btnLancer.setDisable(true); lbTraduit.setVisible(false); lbTraduit.setManaged(false);
                Thread t = new Thread(() -> {
                    try {
                        TranslationService.ResultatTraduction res = translationService.traduire(p.getTitre() + "\n\n" + p.getContenu(), langue);
                        Platform.runLater(() -> { lbTraduit.setText(res.texteTraduit); lbTraduit.setVisible(true); lbTraduit.setManaged(true); btnLancer.setText("Traduire"); btnLancer.setDisable(false); });
                    } catch (Exception ex) { Platform.runLater(() -> { lbTraduit.setText("Erreur : " + ex.getMessage()); lbTraduit.setVisible(true); lbTraduit.setManaged(true); btnLancer.setText("Traduire"); btnLancer.setDisable(false); }); }
                }); t.setDaemon(true); t.start();
            });

            if (moi.getId() == p.getAuteurId()) {
                Separator sepOwner = new Separator(); sepOwner.setStyle("-fx-background-color:#f3f4f6;");
                Button btnModifier = new Button("✏ Modifier"); btnModifier.setStyle("-fx-background-color:transparent;-fx-text-fill:#6b7280;-fx-font-size:11px;-fx-cursor:hand;-fx-border-color:#e5e7eb;-fx-border-radius:6px;-fx-background-radius:6px;-fx-padding:4 10;");
                Button btnSupprimerPost = new Button("🗑 Supprimer"); btnSupprimerPost.setStyle("-fx-background-color:transparent;-fx-text-fill:#ef4444;-fx-font-size:11px;-fx-cursor:hand;-fx-border-color:#fecaca;-fx-border-radius:6px;-fx-background-radius:6px;-fx-padding:4 10;");
                HBox ownerBar = new HBox(8, btnModifier, btnSupprimerPost); ownerBar.setAlignment(Pos.CENTER_RIGHT);
                VBox panelEdit = new VBox(8); panelEdit.setVisible(false); panelEdit.setManaged(false); panelEdit.setStyle("-fx-background-color:#f9fafb;-fx-background-radius:10px;-fx-padding:12;");
                TextField tfEditTitre = new TextField(p.getTitre()); tfEditTitre.setStyle("-fx-border-color:#e5e7eb;-fx-border-radius:8px;-fx-background-radius:8px;-fx-font-size:13px;-fx-font-weight:700;");
                TextArea taEditContenu = new TextArea(p.getContenu()); taEditContenu.setWrapText(true); taEditContenu.setPrefHeight(80); taEditContenu.setStyle("-fx-border-color:#e5e7eb;-fx-border-radius:8px;-fx-background-radius:8px;-fx-font-size:12px;");
                Label lbEditFeedback = new Label(""); lbEditFeedback.setStyle("-fx-font-size:11px;");
                Button btnSauvegarder = new Button("💾 Sauvegarder"); btnSauvegarder.setStyle("-fx-background-color:#1f2937;-fx-text-fill:white;-fx-font-size:12px;-fx-font-weight:600;-fx-background-radius:8px;-fx-cursor:hand;-fx-padding:5 14;");
                Button btnAnnulerEdit = new Button("Annuler"); btnAnnulerEdit.setStyle("-fx-background-color:transparent;-fx-text-fill:#6b7280;-fx-font-size:12px;-fx-cursor:hand;-fx-border-color:#e5e7eb;-fx-border-radius:8px;-fx-background-radius:8px;-fx-padding:5 10;");
                HBox editActions = new HBox(8, btnSauvegarder, btnAnnulerEdit); editActions.setAlignment(Pos.CENTER_LEFT);
                panelEdit.getChildren().addAll(tfEditTitre, taEditContenu, lbEditFeedback, editActions);
                btnModifier.setOnAction(e -> { boolean show = !panelEdit.isVisible(); panelEdit.setVisible(show); panelEdit.setManaged(show); btnModifier.setText(show ? "✕ Fermer" : "✏ Modifier"); });
                btnAnnulerEdit.setOnAction(e -> { panelEdit.setVisible(false); panelEdit.setManaged(false); btnModifier.setText("✏ Modifier"); });
                btnSauvegarder.setOnAction(e -> {
                    String nvT = tfEditTitre.getText().trim(), nvC = taEditContenu.getText().trim();
                    if (nvT.isEmpty() || nvC.isEmpty()) { lbEditFeedback.setStyle("-fx-font-size:11px;-fx-text-fill:#ef4444;"); lbEditFeedback.setText("Titre et contenu obligatoires."); return; }
                    try { forumService.modifierPost(p.getId(), nvT, nvC, moi.getId()); lbEditFeedback.setStyle("-fx-font-size:11px;-fx-text-fill:#059669;"); lbEditFeedback.setText("Modifié — en attente de re-validation."); panelEdit.setVisible(false); panelEdit.setManaged(false); btnModifier.setText("✏ Modifier"); chargerFil(); chargerMesPosts(); }
                    catch (Exception ex) { lbEditFeedback.setStyle("-fx-font-size:11px;-fx-text-fill:#ef4444;"); lbEditFeedback.setText("Erreur : " + ex.getMessage()); }
                });
                btnSupprimerPost.setOnAction(e -> {
                    if (!AlertHelper.confirmer("Supprimer","Supprimer définitivement ce post ?")) return;
                    try { forumService.supprimer(p.getId()); chargerFil(); chargerMesPosts(); }
                    catch (Exception ex) { AlertHelper.erreur("Erreur", ex.getMessage()); }
                });
                card.getChildren().addAll(reactionWrapper, actionBar, sectionComments, panelTrad, sepOwner, ownerBar, panelEdit);
            } else {
                card.getChildren().addAll(reactionWrapper, actionBar, sectionComments, panelTrad);
            }
        } catch (Exception ignored) {}
        return card;
    }

    private void chargerCommentaires(VBox section, ForumPost post, Button btnComment) {
        section.getChildren().clear();
        try {
            List<Comment> comments = commentService.getByPost(post.getId());
            for (Comment c : comments) {
                HBox row = new HBox(10); row.setAlignment(Pos.TOP_LEFT); row.setPadding(new Insets(6,0,6,0));
                Label initiales = new Label(c.getInitiales());
                initiales.setStyle("-fx-background-color:#e0e7ff;-fx-text-fill:#3730a3;-fx-font-weight:700;-fx-font-size:11px;-fx-background-radius:50%;-fx-min-width:32px;-fx-min-height:32px;-fx-pref-width:32px;-fx-pref-height:32px;-fx-alignment:center;");
                VBox bubble = new VBox(2); bubble.setStyle("-fx-background-color:#f3f4f6;-fx-background-radius:12px;-fx-padding:8 12;");
                Label nom = new Label(c.getAuteurNom()); nom.setStyle("-fx-font-weight:700;-fx-font-size:12px;-fx-text-fill:#1f2937;");
                Label texte = new Label(c.getContenu()); texte.setStyle("-fx-font-size:12px;-fx-text-fill:#374151;"); texte.setWrapText(true);
                Label date = new Label(c.getDateFormatee()); date.setStyle("-fx-font-size:10px;-fx-text-fill:#9ca3af;");
                bubble.getChildren().addAll(nom, texte, date);
                HBox.setHgrow(bubble, Priority.ALWAYS);
                try {
                    int nbCLikes = commentLikeService.countLikes(c.getId());
                    boolean cLiked = commentLikeService.hasLiked(c.getId(), moi.getId());
                    Button btnCLike = new Button((cLiked ? "❤ " : "🤍 ") + nbCLikes);
                    btnCLike.setStyle("-fx-background-color:transparent;-fx-border-color:transparent;-fx-font-size:11px;-fx-cursor:hand;-fx-text-fill:" + (cLiked ? "#be185d" : "#9ca3af") + ";-fx-padding:2 6;");
                    final int cid = c.getId();
                    btnCLike.setOnAction(ev -> {
                        try {
                            boolean liked = commentLikeService.toggleLike(cid, moi.getId());
                            int nb = commentLikeService.countLikes(cid);
                            btnCLike.setText((liked ? "❤ " : "🤍 ") + nb);
                            btnCLike.setStyle("-fx-background-color:transparent;-fx-border-color:transparent;-fx-font-size:11px;-fx-cursor:hand;-fx-text-fill:" + (liked ? "#be185d" : "#9ca3af") + ";-fx-padding:2 6;");
                        } catch (Exception ex) { AlertHelper.erreur("Like", ex.getMessage()); }
                    });
                    bubble.getChildren().add(btnCLike);
                } catch (Exception ignored) {}
                row.getChildren().addAll(initiales, bubble);
                section.getChildren().add(row);
            }
            if (comments.isEmpty()) {
                Label none = new Label("Soyez le premier à commenter !"); none.setStyle("-fx-text-fill:#9ca3af;-fx-font-size:12px;-fx-padding:0 0 6 0;");
                section.getChildren().add(none);
            }
            Separator sep2 = new Separator(); section.getChildren().add(sep2);
            HBox inputRow = new HBox(8); inputRow.setAlignment(Pos.CENTER_LEFT);
            Label myInit = new Label(moi.getInitiales()); myInit.setStyle("-fx-background-color:" + roleColor(moi.getRole()) + ";-fx-text-fill:white;-fx-font-weight:700;-fx-font-size:11px;-fx-background-radius:50%;-fx-min-width:32px;-fx-min-height:32px;-fx-pref-width:32px;-fx-pref-height:32px;-fx-alignment:center;");
            TextField tfComment = new TextField(); tfComment.setPromptText("Écrire un commentaire..."); tfComment.setStyle("-fx-background-radius:20px;-fx-border-radius:20px;-fx-border-color:#e5e7eb;-fx-padding:6 12;-fx-font-size:12px;"); HBox.setHgrow(tfComment, Priority.ALWAYS);
            Button btnEnvoyer = new Button("Envoyer"); btnEnvoyer.setStyle("-fx-background-color:#7c3aed;-fx-text-fill:white;-fx-font-size:12px;-fx-font-weight:700;-fx-background-radius:20px;-fx-padding:6 14;-fx-cursor:hand;");
            btnEnvoyer.setOnAction(ev -> {
                String txt = tfComment.getText().trim();
                if (txt.isEmpty()) return;
                try {
                    commentService.addComment(new Comment(post.getId(), moi.getId(), moi.getNomComplet(), txt));
                    // Notifier l'auteur du post
                    if (post.getAuteurId() != moi.getId())
                        notificationService.notifierCommentaire(post.getAuteurId(), moi.getNomComplet(), post.getTitre());
                    tfComment.clear();
                    chargerCommentaires(section, post, btnComment);
                    int nb = commentService.countComments(post.getId());
                    btnComment.setText("💬 " + nb + " Commentaire" + (nb > 1 ? "s" : ""));
                } catch (Exception ex) { AlertHelper.erreur("Commentaire", ex.getMessage()); }
            });
            inputRow.getChildren().addAll(myInit, tfComment, btnEnvoyer);
            section.getChildren().add(inputRow);
        } catch (Exception e) {
            Label err = new Label("Impossible de charger les commentaires."); err.setStyle("-fx-text-fill:#ef4444;-fx-font-size:12px;");
            section.getChildren().add(err);
        }
    }

    private void chargerMesPosts() {
        vbMesPosts.getChildren().clear();
        try {
            List<ForumPost> mes = forumService.getMesPostsPar(moi.getId());
            lbNbMesPosts.setText(mes.size() + " post" + (mes.size() > 1 ? "s" : ""));
            for (ForumPost p : mes) {
                HBox row = new HBox(8); row.setAlignment(Pos.CENTER_LEFT); row.setPadding(new Insets(8,12,8,12)); row.setStyle("-fx-background-color:#f9fafb;-fx-background-radius:10px;");
                Label statut = new Label(p.getStatut() == ForumPost.Statut.ACCEPTE ? "✅" : p.getStatut() == ForumPost.Statut.REFUSE ? "❌" : "⏳");
                Label titreL = new Label(p.getTitre().length() > 30 ? p.getTitre().substring(0,30) + "…" : p.getTitre()); titreL.setStyle("-fx-font-size:12px;-fx-text-fill:#374151;"); HBox.setHgrow(titreL, Priority.ALWAYS);
                row.getChildren().addAll(statut, titreL);
                vbMesPosts.getChildren().add(row);
            }
            if (mes.isEmpty()) { Label none = new Label("Aucun post soumis."); none.setStyle("-fx-text-fill:#9ca3af;-fx-font-size:12px;"); vbMesPosts.getChildren().add(none); }
        } catch (Exception ignored) {}
    }

    @FXML private void ouvrirNotifications() {
        try {
            notificationService.marquerToutesLues(moi.getId());
            lbBadge.setVisible(false); lbBadge.setManaged(false);
            List<Notification> notifs = notificationService.getByUser(moi.getId());
            VBox content = new VBox(8); content.setPadding(new Insets(12,16,12,16)); content.setPrefWidth(380);
            if (notifs.isEmpty()) {
                Label none = new Label("Aucune notification pour le moment."); none.setStyle("-fx-text-fill:#9ca3af;-fx-font-size:13px;"); content.getChildren().add(none);
            } else {
                for (Notification n : notifs) {
                    HBox row = new HBox(12); row.setAlignment(Pos.TOP_LEFT); row.setPadding(new Insets(8,0,8,0)); row.setStyle("-fx-border-color:transparent transparent #f3f4f6 transparent;-fx-border-width:0 0 1 0;");
                    Label icone = new Label(n.getIcone()); icone.setStyle("-fx-font-size:18px;");
                    VBox info = new VBox(3);
                    Label msg = new Label(n.getMessage()); msg.setWrapText(true); msg.setMaxWidth(300); msg.setStyle("-fx-font-size:12px;-fx-text-fill:#1f2937;");
                    Label date = new Label(n.getDateFormatee()); date.setStyle("-fx-font-size:10px;-fx-text-fill:#9ca3af;");
                    info.getChildren().addAll(msg, date);
                    row.getChildren().addAll(icone, info);
                    content.getChildren().add(row);
                }
            }
            ScrollPane sp = new ScrollPane(content); sp.setFitToWidth(true); sp.setMaxHeight(400); sp.setStyle("-fx-background-color:transparent;-fx-border-color:transparent;");
            Dialog<Void> dialog = new Dialog<>(); dialog.setTitle("Notifications"); dialog.setHeaderText(null); dialog.getDialogPane().setContent(sp); dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE); dialog.getDialogPane().setStyle("-fx-background-color:white;"); dialog.showAndWait();
        } catch (Exception e) { AlertHelper.erreur("Notifications", e.getMessage()); }
    }

    private void chargerNotifications() {
        try {
            int nonLues = notificationService.compterNonLues(moi.getId());
            lbBadge.setText(String.valueOf(nonLues));
            lbBadge.setVisible(nonLues > 0); lbBadge.setManaged(nonLues > 0);
        } catch (Exception ignored) {}
    }

    @FXML private void toggleTheme() { ThemeManager.toggle(vbFil.getScene()); majBoutonTheme(); }
    private void majBoutonTheme() { if (btnTheme != null) btnTheme.setText(ThemeManager.isDark() ? "☀  Mode clair" : "🌙  Mode sombre"); }

    private void chargerReputation() {
        try {
            int pts = reputationService.getReputation(moi.getId());
            String badge = ReputationService.getBadge(pts), color = ReputationService.getBadgeColor(pts), prog = ReputationService.getProgression(pts);
            lbBadgeReputation.setText(badge);
            lbBadgeReputation.setStyle("-fx-background-color:" + color + ";-fx-text-fill:white;-fx-font-size:11px;-fx-font-weight:700;-fx-background-radius:20px;-fx-padding:3 12;");
            lbPointsReputation.setText(pts + " pts — " + prog);
        } catch (Exception ignored) {}
    }

    @FXML private void seDeconnecter() {
        stopScheduler();
        chatService.setOffline(moi.getId());
        SessionManager.logout();
        SceneManager.naviguer("login.fxml", (Stage) vbFil.getScene().getWindow(), "EduNova");
    }

    @FXML private void retourDashboard() {
        stopScheduler();
        chatService.setOffline(moi.getId());
        if (previousRoot != null) vbFil.getScene().setRoot(previousRoot);
    }

    private void stopScheduler() {
        if (scheduler != null && !scheduler.isShutdown()) scheduler.shutdownNow();
    }

    private void feedback(String msg, boolean ok) {
        lbFeedback.setStyle(ok ? "-fx-text-fill:#16a34a;-fx-font-weight:700;-fx-font-size:12px;" : "-fx-text-fill:#ef4444;-fx-font-weight:700;-fx-font-size:12px;");
        lbFeedback.setText(msg);
    }

    private String capitalize(String s) { if (s == null || s.isEmpty()) return s; return s.substring(0,1).toUpperCase() + s.substring(1).toLowerCase(); }

    private String roleColor(String role) {
        if (role == null) return "#6b7280";
        return switch (role.toLowerCase()) {
            case "admin"   -> "#7c3aed";
            case "student" -> "#2563eb";
            case "parent"  -> "#059669";
            case "teacher" -> "#d97706";
            default        -> "#6b7280";
        };
    }

    private void afficherProfilUtilisateur(int userId, String nom, String role) {
        int[] stats = userService.getUserStats(userId);
        int totalPosts = stats[0], acceptedPosts = stats[1], reputation = stats[2];
        VBox content = new VBox(12); content.setPadding(new Insets(20,24,20,24)); content.setAlignment(Pos.CENTER); content.setPrefWidth(300);
        Label av = new Label(nom.length() >= 2 ? (nom.trim().split("\\s+").length >= 2 ? "" + nom.trim().split("\\s+")[0].charAt(0) + nom.trim().split("\\s+")[1].charAt(0) : nom.substring(0,2)).toUpperCase() : "?");
        av.setStyle("-fx-background-color:" + roleColor(role) + ";-fx-text-fill:white;-fx-font-weight:700;-fx-font-size:22px;-fx-background-radius:50%;-fx-min-width:64px;-fx-min-height:64px;-fx-pref-width:64px;-fx-pref-height:64px;-fx-alignment:center;");
        Label lbNom = new Label(nom); lbNom.setStyle("-fx-font-size:16px;-fx-font-weight:700;-fx-text-fill:#1f2937;");
        Label lbRole = new Label(role.substring(0,1).toUpperCase() + role.substring(1).toLowerCase()); lbRole.setStyle("-fx-background-color:" + roleColor(role) + ";-fx-text-fill:white;-fx-font-size:11px;-fx-font-weight:600;-fx-background-radius:20px;-fx-padding:3 12;");
        Label lbBadgeL = new Label(ReputationService.getBadge(reputation)); lbBadgeL.setStyle("-fx-background-color:" + ReputationService.getBadgeColor(reputation) + ";-fx-text-fill:white;-fx-font-size:11px;-fx-font-weight:700;-fx-background-radius:20px;-fx-padding:3 12;");
        Separator sep = new Separator();
        HBox statsRow = new HBox(20); statsRow.setAlignment(Pos.CENTER);
        VBox c1 = new VBox(2); c1.setAlignment(Pos.CENTER); Label l1 = new Label(String.valueOf(totalPosts)); l1.setStyle("-fx-font-size:22px;-fx-font-weight:900;-fx-text-fill:#1f2937;"); Label l1l = new Label("Posts"); l1l.setStyle("-fx-font-size:11px;-fx-text-fill:#9ca3af;"); c1.getChildren().addAll(l1,l1l);
        VBox c2 = new VBox(2); c2.setAlignment(Pos.CENTER); Label l2 = new Label(String.valueOf(acceptedPosts)); l2.setStyle("-fx-font-size:22px;-fx-font-weight:900;-fx-text-fill:#059669;"); Label l2l = new Label("Acceptés"); l2l.setStyle("-fx-font-size:11px;-fx-text-fill:#9ca3af;"); c2.getChildren().addAll(l2,l2l);
        VBox c3 = new VBox(2); c3.setAlignment(Pos.CENTER); Label l3 = new Label(String.valueOf(reputation)); l3.setStyle("-fx-font-size:22px;-fx-font-weight:900;-fx-text-fill:#7c3aed;"); Label l3l = new Label("Points"); l3l.setStyle("-fx-font-size:11px;-fx-text-fill:#9ca3af;"); c3.getChildren().addAll(l3,l3l);
        statsRow.getChildren().addAll(c1,c2,c3);
        content.getChildren().addAll(av,lbNom,lbRole,lbBadgeL,sep,statsRow);
        Dialog<Void> dialog = new Dialog<>(); dialog.setTitle("Profil"); dialog.setHeaderText(null); dialog.getDialogPane().setContent(content); dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE); dialog.getDialogPane().setStyle("-fx-background-color:white;"); dialog.showAndWait();
    }

    private String reactionLabel(String emoji, String[][] reactions) { for (String[] r : reactions) if (r[0].equals(emoji)) return r[1]; return "J'aime"; }
    private String reactionColor(String emoji, String[][] reactions) { for (String[] r : reactions) if (r[0].equals(emoji)) return r[2]; return "#6b7280"; }
    private String reactionBg(String emoji, String[][] reactions)    { for (String[] r : reactions) if (r[0].equals(emoji)) return r[3]; return "#f9fafb"; }

    // ══════════════════════════════════════════════════════════
    // CHAT — SIDEBAR DROITE
    // ══════════════════════════════════════════════════════════

    @FXML private void rafraichirUtilisateurs() { chargerUtilisateurs(); }

    private void chargerUtilisateurs() {
        allUsers = chatService.getUtilisateursAvecPresence(moi.getId());
        afficherUtilisateurs(allUsers);
        majChatBadge();
    }

    private void filtrerUtilisateurs(String kw) {
        if (allUsers == null) return;
        if (kw == null || kw.isBlank()) { afficherUtilisateurs(allUsers); return; }
        String lower = kw.toLowerCase();
        List<ChatService.UserPresence> filtered = allUsers.stream()
                .filter(u -> u.nom.toLowerCase().contains(lower))
                .toList();
        afficherUtilisateurs(filtered);
    }

    private void afficherUtilisateurs(List<ChatService.UserPresence> users) {
        vbUsers.getChildren().clear();
        if (users.isEmpty()) {
            Label none = new Label("Aucun utilisateur");
            none.setStyle("-fx-text-fill:#9ca3af;-fx-font-size:11px;-fx-padding:8 0;");
            vbUsers.getChildren().add(none);
            return;
        }
        for (ChatService.UserPresence u : users) {
            int unread = chatService.compterNonLusDepuis(u.userId, moi.getId());
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(7, 10, 7, 10));
            row.setStyle("-fx-background-color:transparent;-fx-background-radius:10px;-fx-cursor:hand;");
            row.setOnMouseEntered(e -> row.setStyle("-fx-background-color:#f5f3ff;-fx-background-radius:10px;-fx-cursor:hand;"));
            row.setOnMouseExited(e  -> row.setStyle("-fx-background-color:transparent;-fx-background-radius:10px;-fx-cursor:hand;"));

            // Avatar + indicateur en ligne
            StackPane avatarStack = new StackPane();
            Label avatarLbl = new Label(u.getInitiales());
            avatarLbl.setStyle("-fx-background-color:" + u.getRoleColor() + ";-fx-text-fill:white;-fx-font-weight:700;-fx-font-size:12px;-fx-background-radius:50%;-fx-min-width:36px;-fx-min-height:36px;-fx-pref-width:36px;-fx-pref-height:36px;-fx-alignment:center;");
            Label dot = new Label();
            dot.setStyle("-fx-background-color:" + (u.isOnline ? "#22c55e" : "#9ca3af") + ";-fx-background-radius:50%;-fx-min-width:10px;-fx-min-height:10px;-fx-pref-width:10px;-fx-pref-height:10px;-fx-border-color:white;-fx-border-radius:50%;-fx-border-width:1.5;");
            StackPane.setAlignment(dot, Pos.BOTTOM_RIGHT);
            avatarStack.getChildren().addAll(avatarLbl, dot);

            VBox info = new VBox(2);
            Label nomLbl = new Label(u.nom);
            nomLbl.setStyle("-fx-font-size:12px;-fx-font-weight:700;-fx-text-fill:#1f2937;");
            Label statusLbl = new Label(u.getLastSeenLabel());
            statusLbl.setStyle("-fx-font-size:10px;-fx-text-fill:" + (u.isOnline ? "#22c55e" : "#9ca3af") + ";");
            info.getChildren().addAll(nomLbl, statusLbl);
            HBox.setHgrow(info, Priority.ALWAYS);

            // Badge messages non lus
            if (unread > 0) {
                Label badge = new Label(String.valueOf(unread));
                badge.setStyle("-fx-background-color:#ef4444;-fx-text-fill:white;-fx-font-size:9px;-fx-font-weight:700;-fx-background-radius:50%;-fx-min-width:18px;-fx-min-height:18px;-fx-pref-width:18px;-fx-pref-height:18px;-fx-alignment:center;");
                row.getChildren().addAll(avatarStack, info, badge);
            } else {
                row.getChildren().addAll(avatarStack, info);
            }

            final int uid = u.userId;
            final String unom = u.nom;
            final boolean online = u.isOnline;
            row.setOnMouseClicked(e -> ouvrirConversation(uid, unom, online, u.getRoleColor(), u.getInitiales()));
            vbUsers.getChildren().add(row);
        }
    }

    private void majChatBadge() {
        try {
            int total = chatService.compterNonLus(moi.getId());
            lbChatBadge.setText(String.valueOf(total));
            lbChatBadge.setVisible(total > 0); lbChatBadge.setManaged(total > 0);
        } catch (Exception ignored) {}
    }

    private void ouvrirConversation(int partnerId, String partnerNom, boolean online,
                                    String avatarColor, String initiales) {
        chatPartnerId  = partnerId;
        chatPartnerNom = partnerNom;

        lbChatAvatar.setText(initiales);
        lbChatAvatar.setStyle("-fx-background-color:" + avatarColor + ";-fx-text-fill:white;-fx-font-weight:700;-fx-font-size:12px;-fx-background-radius:50%;-fx-min-width:34px;-fx-min-height:34px;-fx-pref-width:34px;-fx-pref-height:34px;-fx-alignment:center;");
        lbChatNom.setText(partnerNom);
        lbChatStatut.setText(online ? "🟢 En ligne" : "⚫ Hors ligne");
        lbChatStatut.setStyle("-fx-font-size:10px;-fx-text-fill:" + (online ? "#22c55e" : "#9ca3af") + ";");

        chatPlaceholder.setVisible(false); chatPlaceholder.setManaged(false);
        panelConversation.setVisible(true); panelConversation.setManaged(true);

        // Marquer les messages de ce partenaire comme lus
        chatService.marquerLus(partnerId, moi.getId());
        majChatBadge();
        chargerUtilisateurs(); // rafraîchir les badges dans la liste

        rafraichirMessages();
        if (tfMessage != null) tfMessage.requestFocus();
    }

    @FXML private void fermerConversation() {
        chatPartnerId = -1;
        panelConversation.setVisible(false); panelConversation.setManaged(false);
        chatPlaceholder.setVisible(true); chatPlaceholder.setManaged(true);
    }

    private void rafraichirMessages() {
        if (chatPartnerId < 0) return;
        List<ChatMessage> msgs = chatService.getConversation(moi.getId(), chatPartnerId);
        // Marquer comme lus
        chatService.marquerLus(chatPartnerId, moi.getId());
        Platform.runLater(() -> {
            vbMessages.getChildren().clear();
            for (ChatMessage m : msgs) vbMessages.getChildren().add(creerBulleMessage(m));
            // Scroll to bottom
            spMessages.layout();
            spMessages.setVvalue(1.0);
        });
    }

    private javafx.scene.Node creerBulleMessage(ChatMessage m) {
        boolean isMine = m.getSenderId() == moi.getId();
        VBox wrapper = new VBox(2);
        wrapper.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        wrapper.setMaxWidth(Double.MAX_VALUE);

        VBox bubble = new VBox(4);
        bubble.setMaxWidth(200);
        bubble.setPadding(new Insets(8, 12, 6, 12));
        bubble.setStyle(
            "-fx-background-color:" + (isMine ? "#7c3aed" : "#f3f4f6") + ";" +
            "-fx-background-radius:" + (isMine ? "16 16 4 16" : "16 16 16 4") + ";"
        );

        if (m.isImage()) {
            // Image message
            File f = new File(m.getFichierPath() != null ? m.getFichierPath() : "");
            if (f.exists()) {
                try {
                    ImageView iv = new ImageView(new Image(f.toURI().toString()));
                    iv.setFitWidth(180); iv.setPreserveRatio(true);
                    iv.setStyle("-fx-background-radius:8px;");
                    bubble.getChildren().add(iv);
                } catch (Exception ignored) {}
            }
            if (m.getContenu() != null && !m.getContenu().equals(m.getFichierPath()) && !m.getContenu().isBlank()) {
                Label caption = new Label(m.getContenu());
                caption.setWrapText(true); caption.setMaxWidth(180);
                caption.setStyle("-fx-font-size:11px;-fx-text-fill:" + (isMine ? "white" : "#374151") + ";");
                bubble.getChildren().add(caption);
            }
        } else if (m.isPdf()) {
            // PDF message
            String fileName = m.getFichierPath() != null ? new File(m.getFichierPath()).getName() : "document.pdf";
            HBox pdfRow = new HBox(6); pdfRow.setAlignment(Pos.CENTER_LEFT);
            Label pdfIcon = new Label("📄"); pdfIcon.setStyle("-fx-font-size:20px;");
            VBox pdfInfo = new VBox(2);
            Label pdfName = new Label(fileName.length() > 20 ? fileName.substring(0,20) + "…" : fileName);
            pdfName.setStyle("-fx-font-size:11px;-fx-font-weight:700;-fx-text-fill:" + (isMine ? "white" : "#1f2937") + ";");
            Label pdfSize = new Label("PDF");
            pdfSize.setStyle("-fx-font-size:10px;-fx-text-fill:" + (isMine ? "#e9d5ff" : "#9ca3af") + ";");
            pdfInfo.getChildren().addAll(pdfName, pdfSize);
            pdfRow.getChildren().addAll(pdfIcon, pdfInfo);
            bubble.getChildren().add(pdfRow);
            // Ouvrir le PDF au clic
            if (m.getFichierPath() != null) {
                bubble.setStyle(bubble.getStyle() + "-fx-cursor:hand;");
                bubble.setOnMouseClicked(e -> {
                    try { java.awt.Desktop.getDesktop().open(new File(m.getFichierPath())); }
                    catch (Exception ex) { AlertHelper.erreur("Erreur", "Impossible d'ouvrir le PDF."); }
                });
            }
        } else {
            // Text message
            Label txt = new Label(m.getContenu());
            txt.setWrapText(true); txt.setMaxWidth(180);
            txt.setStyle("-fx-font-size:12px;-fx-text-fill:" + (isMine ? "white" : "#1f2937") + ";");
            bubble.getChildren().add(txt);
        }

        // Heure + seen
        HBox footer = new HBox(4); footer.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        Label heure = new Label(m.getHeureFormatee());
        heure.setStyle("-fx-font-size:9px;-fx-text-fill:" + (isMine ? "#e9d5ff" : "#9ca3af") + ";");
        footer.getChildren().add(heure);
        if (isMine) {
            Label seen = new Label(m.isLu() ? "✓✓" : "✓");
            seen.setStyle("-fx-font-size:9px;-fx-text-fill:" + (m.isLu() ? "#a5f3fc" : "#e9d5ff") + ";");
            footer.getChildren().add(seen);
        }
        bubble.getChildren().add(footer);
        wrapper.getChildren().add(bubble);
        return wrapper;
    }

    @FXML private void envoyerMessage() {
        if (chatPartnerId < 0) return;
        String txt = tfMessage.getText().trim();
        if (txt.isEmpty()) return;
        // Don't clear yet — keep text if send fails
        ChatService.SendResult result = chatService.envoyerMessage(moi.getId(), chatPartnerId, txt);
        if (!result.ok) {
            tfMessage.setStyle("-fx-border-color:#ef4444;-fx-border-radius:20px;-fx-background-radius:20px;");
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2));
            pause.setOnFinished(e -> tfMessage.setStyle("-fx-background-color:#f3f4f6;-fx-border-color:transparent;-fx-background-radius:20px;-fx-font-size:12px;-fx-padding:6 12;"));
            pause.play();
            return;
        }
        tfMessage.clear();
        rafraichirMessages();
    }

    @FXML private void envoyerImage() {
        if (chatPartnerId < 0) return;
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une image");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images","*.png","*.jpg","*.jpeg","*.gif","*.webp"));
        File f = fc.showOpenDialog(vbFil.getScene().getWindow());
        if (f == null) return;
        // Demander une légende optionnelle
        TextInputDialog captionDlg = new TextInputDialog();
        captionDlg.setTitle("Légende"); captionDlg.setHeaderText(null); captionDlg.setContentText("Légende (optionnel) :");
        String caption = captionDlg.showAndWait().orElse("");
        chatService.envoyerFichier(moi.getId(), chatPartnerId, "IMAGE", f.getAbsolutePath(), caption);
        rafraichirMessages();
    }

    @FXML private void envoyerPdf() {
        if (chatPartnerId < 0) return;
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir un PDF");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF","*.pdf"));
        File f = fc.showOpenDialog(vbFil.getScene().getWindow());
        if (f == null) return;
        chatService.envoyerFichier(moi.getId(), chatPartnerId, "PDF", f.getAbsolutePath(), f.getName());
        rafraichirMessages();
    }
}
