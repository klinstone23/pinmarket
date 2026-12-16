import { useCallback, useEffect, useMemo, useState } from 'react'
import { ArrowUpRight, Bell, Bookmark, Camera, Check, Compass, Heart, LayoutDashboard, LogOut, Menu, Plus, Search, ShoppingBag, SlidersHorizontal, Sparkles, Store, Trash2, X, Edit3, Play, MessageCircle, ShieldCheck, BadgeCheck, Users, ClipboardList, RefreshCw } from 'lucide-react'
import { api, assetUrl, getToken, setToken } from './api.js'
import PhoneField from './PhoneField.jsx'
import './i18n.js'
import { useTranslation } from 'react-i18next'
import './App.css'
import SocialHub from './SocialHub.jsx'
import CommunityCenter from './CommunityCenter.jsx'
import SellerStories from './SellerStories.jsx'
import Messages from './Messages.jsx'
import SeasonalCelebration from './SeasonalCelebration.jsx'

const categories = ['All', 'Fashion', 'Electronics', 'Home & Living', 'Accessories', 'Beauty', 'Other']
const money = value => `${Number(value || 0).toLocaleString('fr-FR')} FCFA`
const initialForm = { name: '', price: '', category: 'Fashion', imageUrl: '', imageIds: [], description: '', published: true }

function App() {
  const { t, i18n } = useTranslation()
  const changeLanguage = language => {
    localStorage.setItem('pinmarket-language', language)
    i18n.changeLanguage(language)
  }
  const [account, setAccount] = useState(null)
  const [sellerSubscriberCount, setSellerSubscriberCount] = useState(null)
  const [messageContact, setMessageContact] = useState(null)
  const [messageStory, setMessageStory] = useState(null)
  const [products, setProducts] = useState([])
  const [saved, setSaved] = useState([])
  const [query, setQuery] = useState('')
  const [category, setCategory] = useState('All')
  const [view, setView] = useState('home')
  const [selected, setSelected] = useState(null)
  const [productLoading, setProductLoading] = useState(false)
  const [productError, setProductError] = useState('')
  const [pendingProductId, setPendingProductId] = useState(null)
  const [authOpen, setAuthOpen] = useState(false)
  const [authMode, setAuthMode] = useState('login')
  const [sellerSignup, setSellerSignup] = useState(false)
  const [mobileMenu, setMobileMenu] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [authForm, setAuthForm] = useState({ name: '', email: '', password: '', shopName: '', whatsapp: '' })
  const [profileForm, setProfileForm] = useState({ name: '', shopName: '', whatsapp: '', description: '' })
  const [logoFile, setLogoFile] = useState(null)
  const [coverFile, setCoverFile] = useState(null)
  const [sellerRoleUser, setSellerRoleUser] = useState(null)
  const [sellerRoleForm, setSellerRoleForm] = useState({ shopName: '', whatsapp: '' })
  const [adminStats, setAdminStats] = useState(null)
  const [adminUsers, setAdminUsers] = useState([])
  const [adminCategories, setAdminCategories] = useState([])
  const [categoryOptions, setCategoryOptions] = useState(categories.slice(1))
  const [form, setForm] = useState(initialForm)
  const [editing, setEditing] = useState(null)
  const [showAdminEditor, setShowAdminEditor] = useState(false)
  const [imageFiles, setImageFiles] = useState([])
  const [saving, setSaving] = useState(false)
  const [page, setPage] = useState(1)
  const [pages, setPages] = useState(1)
  const [notifications, setNotifications] = useState([])
  const [unreadCount, setUnreadCount] = useState(0)
  const [notificationsOpen, setNotificationsOpen] = useState(false)
  const [followedStores, setFollowedStores] = useState([])
  const [superAdminStats, setSuperAdminStats] = useState(null)
  const [superAdminUsers, setSuperAdminUsers] = useState([])
  const [superAdminVerified, setSuperAdminVerified] = useState([])
  const [superAdminAudit, setSuperAdminAudit] = useState([])
  const [superAdminQuery, setSuperAdminQuery] = useState('')
  const [superAdminRole, setSuperAdminRole] = useState('')
  const [superAdminSection, setSuperAdminSection] = useState('overview')
  const [superAdminLoading, setSuperAdminLoading] = useState(false)
  const [superAdminError, setSuperAdminError] = useState('')
  const imagePreviews = useMemo(() => imageFiles.map(file => URL.createObjectURL(file)), [imageFiles])
  const logoPreview = useMemo(() => logoFile ? URL.createObjectURL(logoFile) : '', [logoFile])
  const coverPreview = useMemo(() => coverFile ? URL.createObjectURL(coverFile) : '', [coverFile])

  const notify = message => { setNotice(message); window.setTimeout(() => setNotice(''), 3000) }
  const openProduct = useCallback(async productOrId => {
    const id = typeof productOrId === 'object' ? productOrId?.id : productOrId
    if (!id) return
    setSelected(null)
    setPendingProductId(String(id))
    setProductError('')
    setProductLoading(true)
    try {
      const detail = await api(`/products/${encodeURIComponent(id)}`)
      setSelected(detail)
    } catch (err) {
      setProductError(err.message || 'Unable to load product details.')
    } finally {
      setProductLoading(false)
    }
  }, [])
  const handleSellerSubscriberCount = useCallback(count => setSellerSubscriberCount(count), [])
  const goHome = () => { setView('home'); setPage(1); setCategory('All'); setQuery('') }
  const refreshAccount = useCallback(async () => {
    if (!getToken()) return
    try {
      const user = await api('/auth/me')
      setAccount(user)
      setView(user.role === 'SUPER_ADMIN' ? 'superadmin' : user.role === 'SELLER' || user.seller ? 'dashboard' : 'home')
      setProfileForm({ name: user.name, shopName: user.seller?.shopName || '', whatsapp: user.seller?.whatsapp || '', description: user.seller?.description || '' })
    }
    catch { setToken(null); setAccount(null) }
  }, [])

  const loadProducts = useCallback(async () => {
    setLoading(true); setError('')
    try {
      if (view === 'account' || view === 'superadmin') {
        setProducts([])
        setPages(1)
      } else if (view === 'admin' && account?.role !== 'ADMIN') {
        setProducts([])
      } else if (view === 'admin' && account?.role === 'ADMIN') {
        const [result, users, categoryList] = await Promise.all([api('/admin/dashboard'), api('/admin/users'), api('/categories')])
        setProducts(result.products); setAdminStats(result.stats); setAdminUsers(users); setAdminCategories(categoryList); setCategoryOptions(categoryList.map(item => item.name)); setPages(1)
      } else if (view === 'saved') {
        if (account?.role !== 'CUSTOMER') { setProducts([]); setPages(1) }
        else { const result = await api('/saved'); setProducts(result); setSaved(result.map(product => product.id)); setPages(1) }
      } else if (view === 'dashboard' && account) {
        const result = await api('/seller/products'); setProducts(result.items || result); setPages(1)
      } else {
        const params = new URLSearchParams({ page: String(page), limit: '20' })
        if (query.trim()) params.set('q', query.trim())
        if (category !== 'All') params.set('category', category)
        const result = await api(`/products?${params}`)
        setProducts(result.items); setPages(result.pages || 1)
      }
    } catch (err) { setError(err.message); setProducts([]) }
    finally { setLoading(false) }
  }, [account, category, page, query, view])

  const loadSuperAdmin = useCallback(async () => {
    if (account?.role !== 'SUPER_ADMIN') return
    setSuperAdminLoading(true)
    setSuperAdminError('')
    try {
      const params = new URLSearchParams()
      if (superAdminQuery.trim()) params.set('q', superAdminQuery.trim())
      if (superAdminRole) params.set('role', superAdminRole)
      const [stats, users, verified, audit] = await Promise.all([
        api('/super-admin/dashboard'),
        api(`/super-admin/users?${params.toString()}`),
        api('/super-admin/verified'),
        api('/super-admin/audit')
      ])
      setSuperAdminStats(stats)
      setSuperAdminUsers(users)
      setSuperAdminVerified(verified)
      setSuperAdminAudit(audit)
    } catch (err) {
      setSuperAdminError(err.message || 'Unable to load Super Admin dashboard.')
    } finally {
      setSuperAdminLoading(false)
    }
  }, [account?.role, superAdminQuery, superAdminRole])

  const toggleVerification = async user => {
    try {
      const updated = await api(`/super-admin/users/${encodeURIComponent(user.id)}/verification`, {
        method: 'PUT',
        body: JSON.stringify({ verified: !user.verified })
      })
      await loadSuperAdmin()
      notify(updated.verified ? `${updated.name} is now verified.` : `Verification removed for ${updated.name}.`)
    } catch (err) {
      notify(err.message || 'Unable to update verification.')
    }
  }

  const loadNotifications = useCallback(async () => {
    if (account?.role !== 'CUSTOMER') return
    try { const result = await api('/notifications?page=1&limit=10'); setNotifications(result.items); setUnreadCount(result.unreadCount) } catch { /* keep the marketplace available if notifications are temporarily offline */ }
  }, [account])

  useEffect(() => {
    if (!account?.id || !['CUSTOMER', 'SELLER'].includes(account.role)) {
      setFollowedStores([])
      return undefined
    }

    let active = true
    api('/follows')
      .then(ids => {
        if (active) setFollowedStores(Array.isArray(ids) ? ids.map(String) : [])
      })
      .catch(() => {
        if (active) setFollowedStores([])
      })

    return () => { active = false }
  }, [account?.id, account?.role])

  useEffect(() => { refreshAccount() }, [refreshAccount])
  useEffect(() => { api('/categories').then(result => setCategoryOptions(result.map(item => item.name))).catch(() => {}) }, [])
  useEffect(() => { loadProducts() }, [loadProducts])
  useEffect(() => {
    if (view === 'superadmin' && account?.role === 'SUPER_ADMIN') loadSuperAdmin()
  }, [view, account?.role, loadSuperAdmin])
  useEffect(() => { if (account?.role === 'CUSTOMER') api('/saved').then(result => setSaved(result.map(product => product.id))).catch(() => setSaved([])); else setSaved([]) }, [account])
  useEffect(() => { loadNotifications(); if (account?.role !== 'CUSTOMER') return undefined; const timer = window.setInterval(loadNotifications, 30000); return () => window.clearInterval(timer) }, [account, loadNotifications])
  useEffect(() => () => imagePreviews.forEach(URL.revokeObjectURL), [imagePreviews])
  useEffect(() => {
    if (!authOpen && !selected && !sellerRoleUser) return undefined
    const closeOnEscape = event => { if (event.key === 'Escape') { setAuthOpen(false); setSelected(null); setSellerRoleUser(null) } }
    window.addEventListener('keydown', closeOnEscape)
    return () => window.removeEventListener('keydown', closeOnEscape)
  }, [authOpen, selected, sellerRoleUser])
  useEffect(() => {
    const id = new URLSearchParams(window.location.search).get('product')
    if (id) openProduct(id)
  }, [openProduct])

  const visibleProducts = useMemo(() => view === 'saved' ? products.filter(product => saved.includes(product.id) && (category === 'All' || product.category.name === category) && `${product.name} ${product.description} ${product.owner.name} ${product.owner.seller?.shopName || ''}`.toLowerCase().includes(query.toLowerCase())) : products, [category, products, query, saved, view])
  const toggleFollowStore = async sellerId => {
    if (!account) {
      openAuth('login')
      return
    }

    sellerId = String(sellerId)

    if (String(account.id) === sellerId) {
      notify('You cannot follow your own boutique.')
      return
    }

    const isFollowing = followedStores.includes(sellerId)

    if (!['CUSTOMER', 'SELLER'].includes(account.role)) {
      notify('Only customers and sellers can follow boutiques.')
      return
    }

    try {
      await api(`/follows/${encodeURIComponent(sellerId)}`, {
        method: isFollowing ? 'DELETE' : 'POST'
      })

      setFollowedStores(current => isFollowing
        ? current.filter(id => id !== sellerId)
        : current.includes(sellerId) ? current : [...current, sellerId]
      )
      notify(isFollowing ? 'Boutique unfollowed.' : 'Boutique followed.')
    } catch (error) {
      notify(error.message || 'Could not update this follow.')
    }
  }

  const openAuth = (mode = 'login', seller = false) => { setAuthMode(mode); setSellerSignup(seller); setAuthOpen(true); setMobileMenu(false) }
  const clearMessageContact = useCallback(() => {
    setMessageContact(null)
    setMessageStory(null)
  }, [])

  const openMessages = (contact, story = null) => {
    if (!account) return openAuth('login')
    if (!contact?.id || String(contact.id) === String(account.id)) return
    setMessageContact(contact)
    setMessageStory(story)
    setView('messages')
    setMobileMenu(false)
  }
  const replyToStory = story => openMessages({
    id: story.sellerId, name: story.sellerName,
    shopName: story.sellerName, role: 'SELLER'
  }, story)
  const handleAuth = async event => {
    event.preventDefault(); setSaving(true)
    try {
      const path = authMode === 'register' ? '/auth/register' : '/auth/login'
      const body = authMode === 'register' ? { ...authForm, seller: sellerSignup, ...(sellerSignup ? {} : { shopName: undefined, whatsapp: undefined }) } : { email: authForm.email, password: authForm.password }
      const result = await api(path, { method: 'POST', body })
      setToken(result.token); setAccount(result.user)
      setProfileForm({ name: result.user.name, shopName: result.user.seller?.shopName || '', whatsapp: result.user.seller?.whatsapp || '', description: result.user.seller?.description || '' })
      setAuthOpen(false); setView(result.user?.role === 'SUPER_ADMIN' ? 'superadmin' : result.user?.role === 'SELLER' || result.user?.seller ? 'dashboard' : 'home'); setPage(1)
      notify(`Welcome, ${result.user.name}!`)
    } catch (err) { notify(err.message) }
    finally { setSaving(false) }
  }
  const logout = () => { setToken(null); setAccount(null); setView('home'); setProducts([]); notify('You have signed out.') }
  const saveProfile = async event => {
    event.preventDefault(); setSaving(true)
    try {
      let user = await api('/profile', { method: 'PUT', body: JSON.stringify(profileForm) })

      if (logoFile || coverFile) {
        const imageIds = {}
        if (logoFile) {
          const data = new FormData()
          data.append('image', logoFile)
          const uploaded = await api('/uploads', { method: 'POST', body: data })
          imageIds.logoImageId = uploaded.id
        }
        if (coverFile) {
          const data = new FormData()
          data.append('image', coverFile)
          const uploaded = await api('/uploads', { method: 'POST', body: data })
          imageIds.coverImageId = uploaded.id
        }
        user = await api('/profile', {
          method: 'PUT',
          body: JSON.stringify({ ...profileForm, ...imageIds })
        })
      }

      setAccount(user)
      setProfileForm({ name: user.name, shopName: user.seller?.shopName || '', whatsapp: user.seller?.whatsapp || '', description: user.seller?.description || '' })
      setLogoFile(null)
      setCoverFile(null)
      notify(user.seller ? 'Account and seller profile saved.' : 'Account details saved.')
      if (user.role === 'SUPER_ADMIN') setView('superadmin')
      else if (user.seller) setView('dashboard')
    } catch (err) { notify(err.message) }
    finally { setSaving(false) }
  }
  const resetForm = () => { setEditing(null); setForm(initialForm); setImageFiles([]); setShowAdminEditor(false) }
  const startEdit = product => { setEditing(product.id); setShowAdminEditor(true); setForm({ name: product.name, price: String(product.price), category: product.category.name, imageUrl: product.imageUrl, imageIds: product.images?.map(image => image.id) || [], description: product.description, published: product.published }); setImageFiles([]); document.getElementById(view === 'admin' ? 'admin-product-form' : 'product-form')?.scrollIntoView({ behavior: 'smooth' }) }
  const openShop = () => {
    if (!account) return openAuth('register', true)
    if (account.role === 'SUPER_ADMIN') return setView('superadmin')
    if (account.seller) return setView('dashboard')
    setProfileForm({ name: account.name, shopName: '', whatsapp: '', description: '' })
    setView('account')
  }
  const saveProduct = async event => {
    event.preventDefault(); setSaving(true)
    try {
      const imageIds = [...(form.imageIds || [])]
      for (const imageFile of imageFiles) { const data = new FormData(); data.append('image', imageFile); imageIds.push((await api('/uploads', { method: 'POST', body: data })).id) }
      const fields = { ...form }; delete fields.imageUrl
      const body = JSON.stringify({ ...fields, imageIds, price: Number(form.price) })
      const savedProduct = await api(editing ? `/products/${editing}` : '/products', { method: editing ? 'PATCH' : 'POST', body })
      setProducts(current => editing ? current.map(item => item.id === editing ? savedProduct : item) : [savedProduct, ...current])
      resetForm(); notify(editing ? 'Product updated.' : 'Product created.')
    } catch (err) { notify(err.message) }
    finally { setSaving(false) }
  }
  const deleteProduct = async id => {
    if (!window.confirm('Delete this product?')) return
    try { await api(`/products/${id}`, { method: 'DELETE' }); setProducts(current => current.filter(item => item.id !== id)); setSaved(current => current.filter(item => item !== id)); notify('Product deleted.') }
    catch (err) { notify(err.message) }
  }
  const toggleSaved = async id => {
    if (!account) return openAuth('login')
    if (account.role !== 'CUSTOMER') return notify('Saved products are available to customer accounts.')
    try { const removing = saved.includes(id); await api(`/saved/${id}`, { method: removing ? 'DELETE' : 'POST' }); setSaved(current => removing ? current.filter(item => item !== id) : [...current, id]) }
    catch (err) { notify(err.message) }
  }
  const openNotification = async item => {
    try { if (!item.readAt) { await api(`/notifications/${item.id}/read`, { method: 'PATCH' }); setNotifications(current => current.map(n => n.id === item.id ? { ...n, readAt: new Date().toISOString() } : n)); setUnreadCount(count => Math.max(0, count - 1)) } if (item.productId) { setView('home'); await openProduct(item.productId) } setNotificationsOpen(false) }
    catch (err) { notify(err.message) }
  }
  const markAllNotificationsRead = async () => { try { await api('/notifications/read-all', { method: 'PATCH' }); setNotifications(current => current.map(item => ({ ...item, readAt: item.readAt || new Date().toISOString() }))); setUnreadCount(0) } catch (err) { notify(err.message) } }
  const changeUserRole = async (user, role) => {
    if (role === user.role) return
    if (role === 'SELLER') {
      setSellerRoleUser(user)
      setSellerRoleForm({
        shopName: user.seller?.shopName || '',
        whatsapp: user.seller?.whatsapp || '',
      })
      return
    }
    try {
      await api(`/admin/users/${user.id}/role`, {
        method: 'PUT',
        body: JSON.stringify({ role }),
      })
      notify('Account role updated.')
      await loadProducts()
    } catch (err) {
      notify(err.message)
      await loadProducts()
    }
  }

  const submitSellerRole = async event => {
    event.preventDefault()
    if (!sellerRoleUser) return
    setSaving(true)
    try {
      await api(`/admin/users/${sellerRoleUser.id}/role`, {
        method: 'PUT',
        body: JSON.stringify({
          role: 'SELLER',
          shopName: sellerRoleForm.shopName.trim(),
          whatsapp: sellerRoleForm.whatsapp,
        }),
      })
      setSellerRoleUser(null)
      notify('Account role updated.')
      await loadProducts()
    } catch (err) {
      notify(err.message)
    } finally {
      setSaving(false)
    }
  }
  const createCategory = async () => { const name = window.prompt('New category name'); if (!name) return; try { await api('/categories', { method: 'POST', body: JSON.stringify({ name }) }); loadProducts() } catch (err) { notify(err.message) } }
  const deleteCategory = async id => { if (!window.confirm('Delete this category? Products assigned to it must be moved first.')) return; try { await api(`/categories/${id}`, { method: 'DELETE' }); loadProducts() } catch (err) { notify(err.message) } }
  const buy = product => {
    const phone = product.owner.seller?.whatsapp?.replace(/\D/g, '')
    if (!phone) return notify('Seller WhatsApp contact is unavailable.')
    const text = `Hello! I am interested in buying:\n\nProduct: ${product.name}\nPrice: ${money(product.price)}\nSeller: ${product.owner.seller.shopName}\nReference: ${product.id}`
    window.open(`https://wa.me/${phone}?text=${encodeURIComponent(text)}`, '_blank', 'noopener,noreferrer')
  }

  return <div className="app-shell">
    <SeasonalCelebration />
    <header className="topbar">
      <button className="brand" onClick={goHome} aria-label="PINMARKET home"><img src="/pinmarket-logo.png" alt="PinMarket — Découvrez, Suivez, Achetez"/><span className="brand-wordmark">PINMARKET</span></button>
      <nav className={`main-nav ${mobileMenu ? 'nav-open' : ''}`}>
        <button className={view === 'home' ? 'nav-active' : ''} onClick={() => { goHome(); setMobileMenu(false) }}><Compass size={19}/>{t('nav.discover')}</button>
        <button className={view === 'stores' ? 'nav-active' : ''} onClick={() => { setView('stores'); setMobileMenu(false) }}><Store size={15}/> Stores</button>
        <button className={view === 'following' ? 'nav-active' : ''} onClick={() => { setView('following'); setMobileMenu(false) }}><Heart size={15}/> Following</button>
        <button className={view === 'reels' ? 'nav-active' : ''} onClick={() => { setView('reels'); setMobileMenu(false) }}><Play size={15}/> Inspire</button>
        {(account?.role === 'CUSTOMER' || account?.role === 'SELLER') && <button className={view === 'messages' ? 'nav-active' : ''} onClick={() => { setMessageContact(null); setMessageStory(null); setView('messages'); setMobileMenu(false) }}><MessageCircle size={15}/> Messages</button>}
        <button className={view === 'saved' ? 'nav-active' : ''} onClick={() => { if (!account) openAuth('login'); else if (account.role !== 'CUSTOMER') notify('Saved products are available to customer accounts.'); else setView('saved'); setMobileMenu(false) }}><Bookmark size={19}/>{t('nav.saved')}</button>
        {account?.seller && <button className={view === 'dashboard' ? 'nav-active' : ''} onClick={() => { setView('dashboard'); setMobileMenu(false) }}><LayoutDashboard size={19}/>{t('nav.seller')}</button>}
        {account?.role === 'ADMIN' && <button className={view === 'admin' ? 'nav-active' : ''} onClick={() => { setView('admin'); setMobileMenu(false) }}>{t('nav.admin')}</button>}
        {account?.role === 'SUPER_ADMIN' && <button className={view === 'superadmin' ? 'nav-active' : ''} onClick={() => { setView('superadmin'); setMobileMenu(false) }}><ShieldCheck size={19}/>Super Admin</button>}
      </nav>
      <div className="header-actions">
        <div className="language-switch" aria-label={t('nav.language')}>
          <button type="button" className={i18n.language.startsWith('en') ? 'language-active' : ''} onClick={() => changeLanguage('en')}>EN</button>
          <button type="button" className={i18n.language.startsWith('fr') ? 'language-active' : ''} onClick={() => changeLanguage('fr')}>FR</button>
        </div>
        <button className="icon-btn mobile-menu-btn" aria-label="Toggle menu" onClick={() => setMobileMenu(!mobileMenu)}>{mobileMenu ? <X size={21}/> : <Menu size={21}/>}</button>
        {account?.role === 'CUSTOMER' && <div className="notification-anchor"><button className="icon-btn notification-trigger" aria-label={`Notifications, ${unreadCount} unread`} aria-expanded={notificationsOpen} onClick={() => { setNotificationsOpen(!notificationsOpen); if (!notificationsOpen) loadNotifications() }}><Bell size={19}/>{unreadCount > 0 && <span className="notification-badge">{unreadCount > 99 ? '99+' : unreadCount}</span>}</button>{notificationsOpen && <div className="notification-menu"><div className="notification-menu-heading"><strong>Notifications</strong><button onClick={markAllNotificationsRead} disabled={unreadCount === 0}>Mark all read</button></div>{notifications.length === 0 ? <p className="notification-empty">You’re all caught up.</p> : notifications.map(item => <button className={`notification-item ${item.readAt ? '' : 'unread'}`} key={item.id} onClick={() => openNotification(item)}>{item.imageUrl && <img src={assetUrl(item.imageUrl)} alt=""/>}<span><strong>{item.productName}</strong><small>{item.message}</small><small>{new Date(item.createdAt).toLocaleString()}</small></span>{!item.readAt && <i aria-label="Unread"/>}</button>)}</div>}</div>}
        {account ? <><button className="profile-chip" onClick={() => setView(account.role === 'SUPER_ADMIN' ? 'superadmin' : 'account')} aria-label="Open account"><span className="avatar">{account.name.charAt(0).toUpperCase()}</span><span className="profile-name">{account.name.split(' ')[0]}</span></button><button className="icon-btn" title="Sign out" aria-label="Sign out" onClick={logout}><LogOut size={19}/></button></> : <><button className="signin-btn" onClick={() => openAuth('login')}>{t('nav.login')}</button><button className="join-btn" onClick={() => openAuth('register')}>{t('nav.join')} <ArrowUpRight size={16}/></button></>}
      </div>
    </header>

    {view === 'superadmin' && account?.role === 'SUPER_ADMIN' ? <main className="dashboard-page superadmin-page">
      <div className="dashboard-heading">
        <div><span className="eyebrow"><ShieldCheck size={15}/> PINMARKET CONTROL CENTER</span><h1>Super Admin</h1><p>Manage platform accounts, verification and activity.</p></div>
        <button className="light-btn" onClick={loadSuperAdmin} disabled={superAdminLoading}><RefreshCw size={16}/> Refresh</button>
      </div>

      <div className="superadmin-tabs">
        <button className={superAdminSection === 'overview' ? 'active' : ''} onClick={() => setSuperAdminSection('overview')}>Overview</button>
        <button className={superAdminSection === 'users' ? 'active' : ''} onClick={() => setSuperAdminSection('users')}><Users size={16}/> Users & verification</button>
        <button className={superAdminSection === 'verified' ? 'active' : ''} onClick={() => setSuperAdminSection('verified')}><BadgeCheck size={16}/> Verified accounts</button>
        <button className={superAdminSection === 'audit' ? 'active' : ''} onClick={() => setSuperAdminSection('audit')}><ClipboardList size={16}/> Audit history</button>
        <button className={superAdminSection === 'stories' ? 'active' : ''} onClick={() => setSuperAdminSection('stories')}>Stories</button>
      </div>

      {superAdminSection === 'stories' && <section className="seller-section"><SellerStories account={account}/></section>}

      {superAdminSection !== 'stories' && superAdminLoading && <div className="empty-state">Loading Super Admin data…</div>}
      {superAdminSection !== 'stories' && superAdminError && <div className="empty-state">{superAdminError}<button className="light-btn" onClick={loadSuperAdmin}>Try again</button></div>}

      {!superAdminLoading && !superAdminError && superAdminSection === 'overview' && <section className="superadmin-stats">
        {[
          ['Total users', superAdminStats?.totalUsers, Users],
          ['Customers', superAdminStats?.customers, Users],
          ['Sellers', superAdminStats?.sellers, Store],
          ['Admins', superAdminStats?.admins, ShieldCheck],
          ['Verified users', superAdminStats?.verifiedUsers, BadgeCheck],
          ['All products', superAdminStats?.totalProducts, ShoppingBag],
          ['Published products', superAdminStats?.publishedProducts, Check]
        ].map(([label, value, Icon]) => <div className="stat-card" key={label}><span><Icon size={17}/> {label}</span><strong>{value ?? 0}</strong></div>)}
      </section>}

      {!superAdminLoading && !superAdminError && superAdminSection === 'users' && <section className="seller-section">
        <div className="section-title"><div><span className="eyebrow">ACCOUNT MANAGEMENT</span><h2>Users & verification</h2></div></div>
        <div className="superadmin-filters">
          <input value={superAdminQuery} onChange={event => setSuperAdminQuery(event.target.value)} placeholder="Search name or email…" aria-label="Search users"/>
          <select value={superAdminRole} onChange={event => setSuperAdminRole(event.target.value)} aria-label="Filter users by role">
            <option value="">All roles</option><option value="CUSTOMER">Customers</option><option value="SELLER">Sellers</option><option value="ADMIN">Admins</option><option value="SUPER_ADMIN">Super Admins</option>
          </select>
        </div>
        <div className="superadmin-user-list">
          {superAdminUsers.length === 0 ? <p className="notification-empty">No matching accounts found.</p> : superAdminUsers.map(user => <div className="superadmin-user-row" key={user.id}>
            <div className="superadmin-user-info"><strong>{user.name} {user.verified && <BadgeCheck className="verified-icon" size={17}/>}</strong><small>{user.email}</small><small>{user.role}{user.verifiedAt ? ` · Verified ${new Date(user.verifiedAt).toLocaleDateString()}` : ''}</small></div>
            {['CUSTOMER', 'SELLER'].includes(user.role) && <button className={user.verified ? 'light-btn' : 'primary-btn'} onClick={() => toggleVerification(user)}>{user.verified ? 'Remove badge' : 'Grant blue badge'}</button>}
          </div>)}
        </div>
      </section>}

      {!superAdminLoading && !superAdminError && superAdminSection === 'verified' && <section className="seller-section">
        <div className="section-title"><div><span className="eyebrow">BLUE BADGE DIRECTORY</span><h2>Verified accounts</h2></div></div>
        <div className="superadmin-user-list">
          {superAdminVerified.length === 0 ? <p className="notification-empty">No verified accounts yet.</p> : superAdminVerified.map(user => <div className="superadmin-user-row" key={user.id}>
            <div className="superadmin-user-info"><strong>{user.name} <BadgeCheck className="verified-icon" size={17}/></strong><small>{user.email}</small><small>{user.role} · Verified {user.verifiedAt ? new Date(user.verifiedAt).toLocaleString() : '—'}</small></div>
            <button className="light-btn" onClick={() => toggleVerification(user)}>Remove badge</button>
          </div>)}
        </div>
      </section>}

      {!superAdminLoading && !superAdminError && superAdminSection === 'audit' && <section className="seller-section">
        <div className="section-title"><div><span className="eyebrow">SECURITY RECORDS</span><h2>Verification audit history</h2></div></div>
        <div className="superadmin-user-list">
          {superAdminAudit.length === 0 ? <p className="notification-empty">No verification actions recorded.</p> : superAdminAudit.map(item => <div className="superadmin-user-row" key={item.id}>
            <div className="superadmin-user-info"><strong>{item.action === 'GRANTED' ? 'Blue badge granted' : 'Blue badge revoked'} · {item.userName}</strong><small>Action by {item.actorName}</small><small>{new Date(item.createdAt).toLocaleString()}</small></div>
          </div>)}
        </div>
      </section>}
    </main> : view === 'admin' && account?.role === 'ADMIN' ? <main className="dashboard-page">
      <div className="dashboard-heading"><div><span className="eyebrow"><LayoutDashboard size={14}/> ADMINISTRATION</span><h1>{t('admin.title')}</h1><p>{t('admin.subtitle')}</p></div><button className="light-btn" onClick={loadProducts}>{t('admin.refresh')}</button></div>
      {loading && <div className="empty-state">Loading admin dashboard…</div>}
      {error && <div className="empty-state">{error}<button className="light-btn" onClick={loadProducts}>Try again</button></div>}
      {!loading && !error && <><div className="stats-grid"><div className="stat-card"><span>{t('admin.accounts')}</span><strong>{adminStats?.users ?? 0}</strong></div><div className="stat-card"><span>{t('admin.allProducts')}</span><strong>{adminStats?.products ?? 0}</strong></div><div className="stat-card"><span>{t('admin.published')}</span><strong>{adminStats?.publishedProducts ?? 0}</strong></div></div>
        <section className="seller-section"><div className="section-title"><div><CommunityCenter mode="admin" account={account}/>
        <span className="eyebrow">ACCOUNT ACCESS</span><h2>{t('admin.users')}</h2></div></div><div className="admin-user-list">{adminUsers.map(user => <div className="admin-user-row" key={user.id}><span><strong>{user.name}</strong><small>{user.email}{user.seller ? ` · ${user.seller.shopName}` : ''}</small></span><select aria-label={`Role for ${user.name}`} value={user.role} onChange={event => changeUserRole(user, event.target.value)}><option>CUSTOMER</option><option>SELLER</option><option>ADMIN</option></select></div>)}</div></section>
        <section className="seller-section"><div className="section-title"><div><span className="eyebrow">TAXONOMY</span><h2>{t('admin.categories')}</h2></div><button className="light-btn" onClick={createCategory}>{t('admin.addCategory')}</button></div><div className="admin-category-list">{adminCategories.map(item => <div key={item.id}><span>{item.name}</span><button className="icon-btn danger" title={`Delete ${item.name}`} aria-label={`Delete ${item.name}`} onClick={() => deleteCategory(item.id)}><Trash2 size={16}/></button></div>)}</div></section>
        {showAdminEditor && <section className="seller-section" id="admin-product-form"><div className="section-title"><div><span className="eyebrow">ADMIN INVENTORY</span><h2>{editing ? 'Edit product' : 'Create product'}</h2></div></div><form className="product-form" onSubmit={saveProduct}><div className="form-grid"><label>Product name *<input value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} required/></label><label>Price (FCFA) *<input type="number" min="1" value={form.price} onChange={e => setForm({ ...form, price: e.target.value })} required/></label><label>Category<select value={form.category} onChange={e => setForm({ ...form, category: e.target.value })}>{categoryOptions.map(item => <option key={item}>{item}</option>)}</select></label><label>Publication status<select value={String(form.published)} onChange={e => setForm({ ...form, published: e.target.value === 'true' })}><option value="true">Published</option><option value="false">Unpublished</option></select></label></div><label>Description<textarea rows="3" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} required/></label><label className="upload-zone"><Camera size={23}/><strong>Upload product images</strong><span>JPG, PNG or WebP · Maximum 5 MB per image</span><input type="file" accept="image/jpeg,image/png,image/webp" multiple onChange={e => setImageFiles(Array.from(e.target.files || []))}/></label>{form.imageUrl && <img className="upload-preview" src={assetUrl(form.imageUrl)} alt="Current product image"/>}{imagePreviews.map((preview, index) => <img className="upload-preview" key={preview} src={preview} alt={`New product image ${index + 1}`}/>)}<div className="form-actions"><button type="button" className="light-btn" onClick={resetForm}>Cancel</button><button className="dark-btn" type="submit" disabled={saving}>{saving ? 'Saving…' : editing ? 'Save product' : 'Create product'}</button></div></form></section>}
        <section className="seller-section"><div className="section-title"><div><span className="eyebrow">MARKETPLACE</span><h2>{t('admin.inventory')}</h2></div></div><div className="inventory-list">{products.map(product => <div className="inventory-item" key={product.id}><img src={assetUrl(product.imageUrl)} alt={product.name}/><div className="inventory-info"><strong>{product.name}</strong><span>{product.category.name} · {money(product.price)} · {product.owner.seller?.shopName || product.owner.name} · {product.published ? 'Published' : 'Unpublished'}</span></div><button className="icon-btn" onClick={() => startEdit(product)} title="Edit product"><Edit3 size={18}/></button><button className="icon-btn danger" onClick={() => deleteProduct(product.id)} title="Delete product"><Trash2 size={18}/></button></div>)}{products.length === 0 && <div className="empty-state">No marketplace products yet.</div>}</div></section></>}
    </main> : view === 'account' && account ? <main className="dashboard-page">
      <div className="dashboard-heading"><div><span className="eyebrow">YOUR ACCOUNT</span><h1>{t('account.title')}</h1><p>{t('account.subtitle')}</p></div><button className="light-btn" onClick={logout}><LogOut size={16}/> Sign out</button></div>
      <form className="product-form account-form" onSubmit={saveProfile}>
        <label>Name<input required minLength="2" value={profileForm.name} onChange={e => setProfileForm({ ...profileForm, name: e.target.value })}/></label>
        <label>Email address<input type="email" value={account.email} readOnly/></label>
        <div className="section-title"><div><span className="eyebrow">SELLER PROFILE</span><h2>{account.seller ? 'Your shop details' : 'Open your shop'}</h2></div></div>
        <label>Shop name<input value={profileForm.shopName} onChange={e => setProfileForm({ ...profileForm, shopName: e.target.value })} placeholder="Your shop name"/></label>
        <label>WhatsApp number<PhoneField value={profileForm.whatsapp} onChange={whatsapp => setProfileForm({ ...profileForm, whatsapp })}/></label>
        <label>Shop description<textarea rows="3" value={profileForm.description} onChange={e => setProfileForm({ ...profileForm, description: e.target.value })} placeholder="Tell customers about your shop"/></label>
        <label className="upload-zone">
          <Camera size={23}/>
          <strong>Upload your shop logo</strong>
          <span>JPG, PNG or WebP · Maximum 5 MB</span>
          <input type="file" accept="image/jpeg,image/png,image/webp" onChange={e => setLogoFile(e.target.files?.[0] || null)}/>
        </label>
        {(logoPreview || account.seller?.logoUrl) && <img className="shop-logo-preview" src={logoPreview || assetUrl(account.seller.logoUrl)} alt="Shop logo preview"/>}
        <label className="upload-zone">
          <Camera size={23}/>
          <strong>Upload your shop cover</strong>
          <span>JPG, PNG or WebP · Maximum 5 MB</span>
          <input type="file" accept="image/jpeg,image/png,image/webp" onChange={e => setCoverFile(e.target.files?.[0] || null)}/>
        </label>
        {(coverPreview || account.seller?.coverUrl) && <img className="shop-cover-preview" src={coverPreview || assetUrl(account.seller.coverUrl)} alt="Shop cover preview"/>}
        <div className="form-actions"><button className="dark-btn" type="submit" disabled={saving}>{saving ? 'Saving…' : 'Save account'}</button></div>
      </form>
    </main> : view === 'dashboard' ? <main className="dashboard-page">
      <div className="dashboard-heading"><div><span className="eyebrow"><LayoutDashboard size={14}/> SELLER STUDIO</span><h1>{t('seller.title')}</h1><p>{t('seller.subtitle')}</p></div><button className="dark-btn" onClick={() => { resetForm(); document.getElementById('product-form')?.scrollIntoView({ behavior: 'smooth' }) }}><Plus size={18}/> Add a product</button></div>
      {!account?.seller && <div className="empty-state">Create a seller profile to list products. <button className="light-btn" onClick={openShop}>Set up your shop</button></div>}
      {account?.seller && <>
        <section className="seller-boutique-header">
          <div className="seller-boutique-cover">
            {account.seller.coverUrl
              ? <img src={assetUrl(account.seller.coverUrl)} alt={`${account.seller.shopName} cover`}/>
              : <div className="seller-cover-placeholder"><Store size={34}/><span>Your boutique cover</span></div>}
          </div>
          <div className="seller-boutique-identity">
            <div className="seller-boutique-logo">
              {account.seller.logoUrl
                ? <img src={assetUrl(account.seller.logoUrl)} alt={`${account.seller.shopName} logo`}/>
                : <span>{(account.seller.shopName || 'P').charAt(0).toUpperCase()}</span>}
            </div>
            <div className="seller-boutique-details">
              <span className="eyebrow">YOUR BOUTIQUE</span>
              <h2>{account.seller.shopName}</h2>
              <p>{account.seller.description || 'Add a description to introduce your boutique to customers.'}</p>
            </div>
            <div className="seller-boutique-followers">
              <strong>{sellerSubscriberCount === null ? '—' : sellerSubscriberCount}</strong>
              <span>Subscribers</span>
            </div>
          </div>
        </section>
        <div className="seller-quick-actions">
          <button className="dark-btn" onClick={() => { resetForm(); document.getElementById('product-form')?.scrollIntoView({ behavior: 'smooth' }) }}><Plus size={17}/> Add product</button>
          <button className="light-btn" onClick={() => document.getElementById('seller-story-upload')?.click()}><Camera size={17}/> Publish image</button>
          <button className="light-btn" onClick={() => setView('account')}><Edit3 size={17}/> Edit boutique</button>
        </div>
        <div className="stats-grid"><div className="stat-card"><span>Your products</span><strong>{products.length}</strong><ShoppingBag/></div><div className="stat-card"><span>Shop name</span><strong>{account.seller.shopName}</strong><Store/></div><div className="stat-card"><span>WhatsApp</span><strong>{account.seller.whatsapp}</strong><Heart/></div></div>
        <SellerStories account={account} onReply={replyToStory}/>
        <CommunityCenter mode="seller" account={account} onSubscriberCount={handleSellerSubscriberCount}/>
        <section className="seller-section" id="product-form"><div className="section-title"><div><span className="eyebrow">YOUR SHOP</span><h2>{editing ? 'Edit your product' : 'Add something beautiful'}</h2></div></div>
          <form className="product-form" onSubmit={saveProduct}><div className="form-grid">
            <label>Product name *<input value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} required/></label>
            <label>Price (FCFA) *<input type="number" min="1" value={form.price} onChange={e => setForm({ ...form, price: e.target.value })} required/></label>
            <label>Category *<select value={form.category} onChange={e => setForm({ ...form, category: e.target.value })}>{categoryOptions.map(item => <option key={item}>{item}</option>)}</select></label>
            <label>Publication status<select value={String(form.published)} onChange={e => setForm({ ...form, published: e.target.value === 'true' })}><option value="true">Published</option><option value="false">Unpublished</option></select></label>
          </div>
          <label>Product description<textarea rows="3" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} required/></label>
          <label className="upload-zone"><Camera size={23}/><strong>Upload a product image</strong><span>JPG, PNG or WebP · Maximum 5 MB</span><input type="file" accept="image/jpeg,image/png,image/webp" multiple onChange={e => setImageFiles(Array.from(e.target.files || []))}/></label>
          {form.imageUrl && <img className="upload-preview" src={assetUrl(form.imageUrl)} alt="Current product image"/>}{imagePreviews.map((preview, index) => <img className="upload-preview" key={preview} src={preview} alt={`New product image ${index + 1}`}/>)}
          <div className="form-actions"><button type="button" className="light-btn" onClick={resetForm}>Clear</button><button type="submit" className="dark-btn" disabled={saving}><Check size={17}/>{saving ? 'Saving…' : editing ? 'Save changes' : 'Create product'}</button></div></form>
        </section>
        <section className="seller-section seller-gallery-section">
          <div className="section-title"><div><span className="eyebrow">YOUR COLLECTION</span><h2>Your product gallery</h2></div></div>
          {products.length ? <div className="seller-product-gallery">{products.map(product => (
            <article className="seller-gallery-card" key={`gallery-${product.id}`}>
              <img src={assetUrl(product.imageUrl)} alt={product.name} loading="lazy"/>
              <div><strong>{product.name}</strong><span>{money(product.price)}</span></div>
            </article>
          ))}</div> : <div className="empty-state">Your product photos will appear here when you add products.</div>}
        </section>
        <section className="seller-section"><div className="section-title"><div><span className="eyebrow">INVENTORY</span><h2>{t('seller.products')}</h2></div></div><div className="inventory-list">{products.map(product => <div className="inventory-item" key={product.id}><img src={assetUrl(product.imageUrl)} alt={product.name}/><div className="inventory-info"><strong>{product.name}</strong><span>{product.category.name} · {money(product.price)} · {product.published ? 'Published' : 'Unpublished'}</span></div><button className="icon-btn" onClick={() => startEdit(product)} title="Edit"><Edit3 size={18}/></button><button className="icon-btn danger" onClick={() => deleteProduct(product.id)} title="Delete"><Trash2 size={18}/></button></div>)}{products.length === 0 && <div className="empty-state">No products yet. Add your first product above.</div>}</div></section>
      </>}
    </main> : view === 'messages' && account ? <Messages account={account} initialContact={messageContact} initialStory={messageStory} onClearContact={clearMessageContact}/> : (view === 'stores' || view === 'following' || view === 'reels') ? <SocialHub
      account={account}
      mode={view}
      products={products}
      followedStores={followedStores}
      onToggleFollow={toggleFollowStore}
      onModeChange={setView}
      onOpenProduct={openProduct}
      onBuy={buy}
      saved={saved}
      onToggleSaved={toggleSaved}
      onMessageSeller={openMessages}
      onReplyStory={replyToStory}
    /> : <main>
      <SellerStories account={account} onReply={replyToStory}/>
      <section className="hero-section"><div className="hero-copy"><span className="eyebrow"><Sparkles size={14}/> DISCOVER SOMETHING DIFFERENT</span><h1>Find things<br/>you'll <span>love.</span></h1><p>A little inspiration, a lot of discovery. Explore products from independent sellers and connect with them directly.</p><button className="dark-btn hero-cta" onClick={() => document.getElementById('discover-feed')?.scrollIntoView({ behavior: 'smooth' })}>{t('home.explore')} <ArrowUpRight size={17}/></button><div className="hero-note"><span className="online-dot"/> Discover. Connect. Buy directly.</div></div><div className="hero-visual"><div className="hero-image hero-image-one"><img src="https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=700" alt="Fashion inspiration"/></div><div className="hero-image hero-image-two"><img src="https://images.unsplash.com/photo-1600210492486-724fe5c67fb0?w=700" alt="Interior inspiration"/></div><div className="hero-image hero-image-three"><img src="https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=700" alt="Sneakers"/></div><div className="floating-note"><span>✦</span> Ideas worth finding</div></div></section>
      <section className="discover-section" id="discover-feed"><div className="feed-heading"><div><span className="eyebrow">{view === 'saved' ? 'YOUR COLLECTION' : 'THE MARKETPLACE'}</span><h2>{view === 'saved' ? 'Things you love.' : 'Explore the good stuff.'}</h2></div><div className="feed-count"><SlidersHorizontal size={16}/>{visibleProducts.length} finds</div></div>
        <div className="search-bar"><Search size={19}/><input placeholder={t("home.search")} value={query} onChange={e => { setQuery(e.target.value); setPage(1) }}/>{query && <button onClick={() => setQuery('')}><X size={17}/></button>}</div>
        <div className="category-row">{['All', ...categoryOptions].map(item => <button key={item} className={category === item ? 'category-active' : ''} onClick={() => { setCategory(item); setPage(1) }}>{item}</button>)}</div>
        {loading && <div className="empty-state">Loading products…</div>}{error && <div className="empty-state">{error}<br/><button className="light-btn" onClick={loadProducts}>Try again</button></div>}
        {!loading && !error && <div className="product-grid">{visibleProducts.map(product => <article className="product-card" key={product.id}><div className="product-image medium" role="button" tabIndex={0} aria-label={`View ${product.name} details`} onClick={() => openProduct(product)} onKeyDown={event => { if (event.target === event.currentTarget && (event.key === 'Enter' || event.key === ' ')) { event.preventDefault(); openProduct(product) } }}><img src={assetUrl(product.imageUrl)} alt={product.name} loading="lazy"/><button className={`save-btn ${saved.includes(product.id) ? 'is-saved' : ''}`} aria-label="Save product" onClick={e => { e.stopPropagation(); toggleSaved(product.id) }}><Heart size={18} fill={saved.includes(product.id) ? 'currentColor' : 'none'}/></button><button className="quick-buy" onClick={e => { e.stopPropagation(); buy(product) }}>{t('home.buy')} <ArrowUpRight size={15}/></button></div><div className="product-info"><div><strong>{product.name}</strong><span>{product.owner.seller?.shopName || product.owner.name}</span></div><b>{money(product.price)}</b></div><button className="details-link" onClick={() => openProduct(product)}>{t('home.details')} <ArrowUpRight size={14}/></button></article>)}</div>}
        {!loading && !error && visibleProducts.length === 0 && <div className="empty-state">{view === 'saved' ? 'You have no saved products.' : 'No products found. Try another search or category.'}</div>}
        {view !== 'saved' && pages > 1 && <div className="form-actions"><button className="light-btn" disabled={page <= 1} onClick={() => setPage(page - 1)}>{t('home.previous')}</button><span>Page {page} of {pages}</span><button className="light-btn" disabled={page >= pages} onClick={() => setPage(page + 1)}>{t('home.next')}</button></div>}
      </section>
      <section className="seller-banner"><div><span className="eyebrow">HAVE SOMETHING TO SELL?</span><h2>Your products deserve<br/>to be discovered.</h2><p>Set up your seller space and connect with customers directly.</p></div><button className="light-btn" onClick={openShop}>Open your shop <ArrowUpRight size={17}/></button></section>
    </main>}

    <footer className="footer"><button className="brand footer-brand" onClick={goHome} aria-label="PINMARKET home"><img src="/pinmarket-logo.png" alt="PinMarket — Découvrez, Suivez, Achetez"/><span className="brand-wordmark">PINMARKET</span></button><span>Discover things. Support sellers. Shop directly.</span><span>Made for discovery ✦</span></footer>
    {(selected || productLoading || productError) && <div className="overlay" onMouseDown={e => { if (e.target === e.currentTarget && !productLoading) { setSelected(null); setProductError('') } }}><div className="product-modal"><button className="modal-close" onClick={() => { setSelected(null); setProductError('') }}><X size={20}/></button>{selected ? <><img src={assetUrl(selected.imageUrl)} alt={selected.name}/>{selected.images?.length > 1 && <div className="product-modal-gallery">{selected.images.map((image, index) => <img key={image.id} src={assetUrl(image.url)} alt={`${selected.name}, image ${index + 1}`}/>)}</div>}<div className="modal-content"><span className="eyebrow">{selected.category.name}</span><h2>{selected.name}</h2><strong className="modal-price">{money(selected.price)}</strong><p>{selected.description}</p><span className="seller-label"><Store size={16}/> Sold by {selected.owner.seller?.shopName || selected.owner.name}</span><button className="dark-btn buy-full" onClick={() => buy(selected)}><ShoppingBag size={18}/> Buy on WhatsApp <ArrowUpRight size={17}/></button><button className="light-btn save-full" onClick={() => toggleSaved(selected.id)}><Heart size={17} fill={saved.includes(selected.id) ? 'currentColor' : 'none'}/>{saved.includes(selected.id) ? 'Saved' : 'Save this product'}</button></div></> : <div className="modal-content"><h2>{productLoading ? 'Loading product details…' : 'Could not load this product'}</h2>{productError && <p>{productError}</p>}{!productLoading && <button className="dark-btn" onClick={() => openProduct(pendingProductId)}>Try again</button>}</div>}</div></div>}
    {authOpen && <div className="overlay" onMouseDown={e => { if (e.target === e.currentTarget) setAuthOpen(false) }}><div className="auth-modal"><button className="modal-close" onClick={() => setAuthOpen(false)}><X size={20}/></button><div className="auth-brand"><img className="auth-logo" src="/pinmarket-logo.png" alt="PinMarket"/><span className="auth-wordmark">PINMARKET</span></div><span className="eyebrow">{t('auth.welcome')}</span><h2>{authMode === 'register' ? 'Your next discovery starts here.' : 'Welcome back.'}</h2><p>{authMode === 'register' ? 'Create your account and join the community.' : 'Enter your email and password to continue.'}</p>
      <form onSubmit={handleAuth}>{authMode === 'register' && <label>Your name<input required minLength="2" value={authForm.name} onChange={e => setAuthForm({ ...authForm, name: e.target.value })}/></label>}<label>Email address<input required type="email" autoComplete="email" value={authForm.email} onChange={e => setAuthForm({ ...authForm, email: e.target.value })}/></label><label>Password<input required type="password" minLength={authMode === 'register' ? 10 : 1} autoComplete={authMode === 'register' ? 'new-password' : 'current-password'} value={authForm.password} onChange={e => setAuthForm({ ...authForm, password: e.target.value })}/></label>{authMode === 'register' && <label className="auth-seller-check"><input type="checkbox" checked={sellerSignup} onChange={e => setSellerSignup(e.target.checked)}/> I want to sell products</label>}{authMode === 'register' && sellerSignup && <><label>Shop name<input required value={authForm.shopName} onChange={e => setAuthForm({ ...authForm, shopName: e.target.value })}/></label><label>WhatsApp number<PhoneField required value={authForm.whatsapp} onChange={whatsapp => setAuthForm({ ...authForm, whatsapp })}/></label></>}<button className="dark-btn auth-submit" disabled={saving} type="submit">{saving ? 'Please wait…' : authMode === 'register' ? 'Create account' : 'Log in'} <ArrowUpRight size={17}/></button></form>
      <p className="auth-switch">{authMode === 'register' ? 'Already have an account?' : 'New to PINMARKET?'} <button onClick={() => setAuthMode(authMode === 'register' ? 'login' : 'register')}>{authMode === 'register' ? 'Log in' : 'Create account'}</button></p></div></div>}
    {sellerRoleUser && <div className="overlay" onMouseDown={e => {
      if (e.target === e.currentTarget && !saving) setSellerRoleUser(null)
    }}>
      <div className="auth-modal seller-role-modal">
        <button className="modal-close" type="button" disabled={saving} onClick={() => setSellerRoleUser(null)}><X size={20}/></button>
        <span className="eyebrow">SELLER ACCOUNT</span>
        <h2>Set up seller shop</h2>
        <p>Enter the shop details for {sellerRoleUser.name}.</p>
        <form onSubmit={submitSellerRole}>
          <label>Shop name
            <input
              required
              minLength="2"
              value={sellerRoleForm.shopName}
              onChange={e => setSellerRoleForm({ ...sellerRoleForm, shopName: e.target.value })}
              placeholder="Enter shop name"
            />
          </label>
          <label>WhatsApp number
            <PhoneField
              required
              value={sellerRoleForm.whatsapp}
              onChange={whatsapp => setSellerRoleForm({ ...sellerRoleForm, whatsapp })}
            />
          </label>
          <div className="form-actions">
            <button type="button" className="light-btn" disabled={saving} onClick={() => setSellerRoleUser(null)}>Cancel</button>
            <button type="submit" className="dark-btn" disabled={saving}>
              {saving ? 'Saving…' : 'Save seller account'}
            </button>
          </div>
        </form>
      </div>
    </div>}
    {notice && <div className="toast"><Check size={17}/>{notice}</div>}
  </div>
}

export default App
