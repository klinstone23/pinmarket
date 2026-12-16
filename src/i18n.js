import i18n from 'i18next'
import { initReactI18next } from 'react-i18next'

const resources = {
  en: {
    translation: {
      'nav.discover': 'Discover',
      'nav.saved': 'Saved',
      'nav.seller': 'Seller studio',
      'nav.admin': 'Admin dashboard',
      'nav.login': 'Log in',
      'nav.join': 'Join PINMARKET',
      'nav.language': 'Choose language'
    }
  },
  fr: {
    translation: {
      'nav.discover': 'Découvrir',
      'nav.saved': 'Favoris',
      'nav.seller': 'Espace vendeur',
      'nav.admin': 'Tableau de bord admin',
      'nav.login': 'Connexion',
      'nav.join': 'Rejoindre PINMARKET',
      'nav.language': 'Choisir la langue'
    }
  }
}


Object.assign(resources.en.translation, {"admin.title": "Marketplace overview.", "admin.subtitle": "Manage published inventory and review marketplace activity.", "admin.refresh": "Refresh data", "admin.accounts": "Accounts", "admin.allProducts": "All products", "admin.published": "Published products", "admin.users": "Users and sellers", "admin.categories": "Categories", "admin.addCategory": "Add category", "admin.inventory": "Product inventory", "account.title": "Account settings.", "account.subtitle": "Update your name or configure your seller shop.", "account.name": "Name", "account.email": "Email address", "account.shopName": "Shop name", "account.whatsapp": "WhatsApp number", "account.save": "Save account", "seller.title": "Your creative space.", "seller.subtitle": "Manage products and connect with customers.", "seller.add": "Add a product", "seller.products": "Your products", "seller.productName": "Product name", "seller.price": "Price (FCFA)", "seller.category": "Category", "seller.status": "Publication status", "seller.description": "Product description", "seller.upload": "Upload a product image", "seller.clear": "Clear", "seller.save": "Save changes", "home.title": "Find things", "home.subtitle": "A little inspiration, a lot of discovery. Explore products from independent sellers and connect with them directly.", "home.explore": "Explore the marketplace", "home.search": "Search for products, ideas, sellers...", "home.buy": "Buy on WhatsApp", "home.details": "View details", "home.previous": "Previous", "home.next": "Next", "auth.welcome": "WELCOME TO PINMARKET", "auth.create": "Create account", "auth.wait": "Please wait…", "auth.password": "Password", "auth.yourName": "Your name", "auth.sell": "I want to sell products"});
Object.assign(resources.fr.translation, {"admin.title": "Aperçu de la marketplace.", "admin.subtitle": "Gérez les produits publiés et suivez l'activité de la marketplace.", "admin.refresh": "Actualiser", "admin.accounts": "Comptes", "admin.allProducts": "Tous les produits", "admin.published": "Produits publiés", "admin.users": "Utilisateurs et vendeurs", "admin.categories": "Catégories", "admin.addCategory": "Ajouter une catégorie", "admin.inventory": "Catalogue de produits", "account.title": "Paramètres du compte.", "account.subtitle": "Modifiez votre nom ou configurez votre boutique.", "account.name": "Nom", "account.email": "Adresse e-mail", "account.shopName": "Nom de la boutique", "account.whatsapp": "Numéro WhatsApp", "account.save": "Enregistrer le compte", "seller.title": "Votre espace créatif.", "seller.subtitle": "Gérez vos produits et échangez avec vos clients.", "seller.add": "Ajouter un produit", "seller.products": "Vos produits", "seller.productName": "Nom du produit", "seller.price": "Prix (FCFA)", "seller.category": "Catégorie", "seller.status": "Statut de publication", "seller.description": "Description du produit", "seller.upload": "Ajouter une image du produit", "seller.clear": "Effacer", "seller.save": "Enregistrer les modifications", "home.title": "Trouvez des articles", "home.subtitle": "Un peu d'inspiration, beaucoup de découvertes. Explorez les produits de vendeurs indépendants et contactez-les directement.", "home.explore": "Explorer la marketplace", "home.search": "Rechercher des produits, idées, vendeurs...", "home.buy": "Acheter sur WhatsApp", "home.details": "Voir les détails", "home.previous": "Précédent", "home.next": "Suivant", "auth.welcome": "BIENVENUE SUR PINMARKET", "auth.create": "Créer un compte", "auth.wait": "Veuillez patienter…", "auth.password": "Mot de passe", "auth.yourName": "Votre nom", "auth.sell": "Je souhaite vendre des produits"});


Object.assign(resources.en.translation, {
  'errors.signIn': 'Please sign in to continue.',
  'errors.sessionExpired': 'Your session has expired. Please sign in again.',
  'errors.permission': 'You do not have permission to access this section.',
  'errors.invalidCredentials': 'Incorrect email or password.',
  'errors.notFound': 'The requested information could not be found.',
  'errors.conflict': 'This information already exists.',
  'errors.badRequest': 'Please check the information you entered.',
  'errors.server': 'Something went wrong on our server. Please try again.',
  'errors.network': 'Cannot connect to the marketplace. Check your connection and try again.',
  'errors.generic': 'Something went wrong. Please try again.'
});

Object.assign(resources.fr.translation, {
  'errors.signIn': 'Veuillez vous connecter pour continuer.',
  'errors.sessionExpired': 'Votre session a expiré. Veuillez vous reconnecter.',
  'errors.permission': "Vous n'avez pas l'autorisation d'accéder à cette section.",
  'errors.invalidCredentials': 'Adresse e-mail ou mot de passe incorrect.',
  'errors.notFound': "Les informations demandées sont introuvables.",
  'errors.conflict': 'Ces informations existent déjà.',
  'errors.badRequest': 'Veuillez vérifier les informations saisies.',
  'errors.server': 'Une erreur est survenue sur notre serveur. Veuillez réessayer.',
  'errors.network': 'Impossible de joindre la marketplace. Vérifiez votre connexion et réessayez.',
  'errors.generic': 'Une erreur est survenue. Veuillez réessayer.'
});

i18n.use(initReactI18next).init({
  resources,
  lng: localStorage.getItem('pinmarket-language') || 'en',
  fallbackLng: 'en',
  interpolation: { escapeValue: false }
})

export default i18n
