import { useEffect, useState } from 'react'
import { ArrowLeft, ArrowUpRight, Heart, Play, Store, Users, X } from 'lucide-react'
import { api, assetUrl } from './api.js'
import SellerStories from './SellerStories.jsx'

const money = value => `${Number(value || 0).toLocaleString('fr-FR')} FCFA`

function StoreCard({ store, followed, onFollow, onOpen }) {
  const seller = store.seller || {}
  return <article className="social-store-card">
    <button className={seller.logoUrl ? 'social-store-cover has-shop-logo' : 'social-store-cover'} onClick={onOpen}>
      {seller.logoUrl
        ? <img className="social-store-cover-logo" src={assetUrl(seller.logoUrl)} alt={`${seller.shopName || store.name} logo`} />
        : seller.coverUrl
          ? <img src={assetUrl(seller.coverUrl)} alt="" />
          : <span className="social-cover-placeholder"><Store size={30}/></span>}
    </button>
    <div className="social-store-details">
      <button className="social-store-name" onClick={onOpen}>
        <span className="social-store-avatar">{(seller.shopName || store.name || 'S').charAt(0).toUpperCase()}</span>
        <span><strong>{seller.shopName || store.name}</strong><small>{store.name}</small></span>
      </button>
      <div className="social-store-actions">
        <button className="light-btn" onClick={onOpen}>Visit shop</button>
        <button className={followed ? 'social-following-btn' : 'dark-btn'}
          onClick={onFollow}>{followed ? 'Following ✓' : 'Follow +'}</button>
      </div>
    </div>
  </article>
}

function ProductTile({ product, onOpen, onBuy, saved, onSave }) {
  const shop = product.owner?.seller?.shopName || product.owner?.name || 'Marketplace seller'
  return <article className="social-product-card">
    <button className="social-product-image" onClick={onOpen}>
      <img src={assetUrl(product.imageUrl)} alt={product.name} loading="lazy"/>
    </button>
    <div className="social-product-meta">
      <div><strong>{product.name}</strong><small><Store size={12}/> {shop}</small></div>
      <b>{money(product.price)}</b>
    </div>
    <div className="social-product-actions">
      <button className="light-btn" onClick={onOpen}>Details</button>
      <button className="dark-btn" onClick={onBuy}>Buy <ArrowUpRight size={14}/></button>
      <button className={`social-heart ${saved ? 'active' : ''}`} aria-label="Save product" onClick={onSave}>
        <Heart size={18} fill={saved ? 'currentColor' : 'none'}/>
      </button>
    </div>
  </article>
}

export default function SocialHub({
  account, mode, products, followedStores, onToggleFollow, onModeChange,
  onOpenProduct, onBuy, saved, onToggleSaved, onMessageSeller, onReplyStory
}) {
  const [selectedStoreId, setSelectedStoreId] = useState(null)
  const [stores, setStores] = useState([])
  const [storesLoading, setStoresLoading] = useState(true)
  const [storesError, setStoresError] = useState('')
  const [boutique, setBoutique] = useState(null)
  const [boutiqueLoading, setBoutiqueLoading] = useState(false)
  const [boutiqueError, setBoutiqueError] = useState('')

  useEffect(() => {
    let active = true
    setStoresLoading(true)
    setStoresError('')

    api('/boutiques')
      .then(result => {
        if (active) setStores(Array.isArray(result) ? result.map(item => ({
          id: item.sellerId,
          name: item.sellerName,
          seller: item.seller,
          subscriberCount: item.subscriberCount
        })) : [])
      })
      .catch(error => {
        if (active) setStoresError(error.message || 'Could not load boutiques.')
      })
      .finally(() => {
        if (active) setStoresLoading(false)
      })

    return () => { active = false }
  }, [])

  useEffect(() => {
    if (!selectedStoreId) {
      setBoutique(null)
      setBoutiqueError('')
      return
    }
    let active = true
    setBoutiqueLoading(true)
    setBoutiqueError('')
    api(`/boutiques/${encodeURIComponent(selectedStoreId)}?page=1&limit=50`)
      .then(result => { if (active) setBoutique(result) })
      .catch(error => { if (active) setBoutiqueError(error.message || 'Could not load this shop.') })
      .finally(() => { if (active) setBoutiqueLoading(false) })
    return () => { active = false }
  }, [selectedStoreId])

  const followedProducts = products.filter(product =>
    followedStores.includes(product.owner?.id)
  )
  const visibleProducts = mode === 'following' ? followedProducts : products
  const profileProducts = boutique?.products?.items || []
  const selectedStore = stores.find(store => store.id === selectedStoreId)
  const title = mode === 'following' ? 'Your following feed' :
    mode === 'reels' ? 'Inspire your next find' : 'Independent boutiques'

  if (selectedStoreId) {
    const store = boutique || selectedStore
    const seller = store?.seller || {}
    return <main className="social-page">
      <button className="social-back" onClick={() => setSelectedStoreId(null)}><ArrowLeft size={17}/> Back to stores</button>
      {boutiqueLoading && <div className="empty-state">Loading boutique…</div>}
      {boutiqueError && <div className="empty-state">{boutiqueError}</div>}
      {store && !boutiqueLoading && <>
        <section className="social-profile-cover">
          {seller.coverUrl && <img src={assetUrl(seller.coverUrl)} alt="Shop cover"/>}
          <div className="social-profile-heading">
            {seller.logoUrl
              ? <img src={assetUrl(seller.logoUrl)} alt="Shop logo"/>
              : <span className="social-profile-avatar">{(seller.shopName || store.sellerName || 'S').charAt(0).toUpperCase()}</span>}
            <div><span className="eyebrow">SELLER BOUTIQUE</span>
              <h1>{seller.shopName || store.sellerName || store.name}</h1>
              <p>{store.sellerName || store.name}</p>
            </div>
            <button className={followedStores.includes(selectedStoreId) ? 'social-following-btn' : 'dark-btn'}
              onClick={() => onToggleFollow(selectedStoreId)}>
              {followedStores.includes(selectedStoreId) ? 'Following ✓' : 'Follow shop +'}
            </button>
            {(!account || String(account.id) !== String(selectedStoreId)) && <button className="light-btn" onClick={() => onMessageSeller?.({ id: selectedStoreId, name: store.sellerName || store.name, shopName: seller.shopName || '', role: 'SELLER' })}>Message Seller</button> }
          </div>
        </section>
        {seller.description && <p className="social-shop-description">{seller.description}</p>}
        <div className="social-shop-stats">
          <span><Users size={15}/> {Number(boutique?.subscriberCount || 0).toLocaleString()} subscribers</span>
        </div>
        <div className="feed-heading"><div><span className="eyebrow">THE COLLECTION</span><h2>Shop this boutique</h2></div><span className="feed-count">{profileProducts.length} products</span></div>
        {profileProducts.length
          ? <div className="social-product-grid">{profileProducts.map(product =>
            <ProductTile key={product.id} product={product}
              onOpen={() => onOpenProduct(product)} onBuy={() => onBuy(product)}
              saved={saved.includes(product.id)} onSave={() => onToggleSaved(product.id)}/>
          )}</div>
          : !boutiqueLoading && <div className="empty-state">This boutique has no published products yet.</div>}
      </>}
    </main>
  }

  return <main className="social-page">
    <SellerStories account={account} onReply={onReplyStory}/>
    <section className="social-intro">
      <span className="eyebrow"><Users size={14}/> THE PINMARKET COMMUNITY</span>
      <h1>{title}</h1>
      <p>Discover independent shops, follow the ones you love, and find your next favourite thing.</p>
      <div className="social-tabs">
        <button className={mode === 'stores' ? 'active' : ''} onClick={() => onModeChange('stores')}><Store size={15}/> Stores</button>
        <button className={mode === 'following' ? 'active' : ''} onClick={() => onModeChange('following')}><Heart size={15}/> Following</button>
        <button className={mode === 'reels' ? 'active' : ''} onClick={() => onModeChange('reels')}><Play size={15}/> Inspire</button>
      </div>
    </section>

    {mode === 'stores' && <>
      <div className="feed-heading"><div><span className="eyebrow">MEET THE SELLERS</span><h2>Shops worth following.</h2></div><span className="feed-count">{stores.length} boutiques</span></div>
      {storesLoading
        ? <div className="empty-state">Loading boutiques…</div>
        : storesError
          ? <div className="empty-state">{storesError}</div>
          : stores.length
        ? <div className="social-store-grid">{stores.map(store =>
          <StoreCard key={store.id} store={store}
            followed={followedStores.includes(store.id)}
            onFollow={() => onToggleFollow(store.id)}
            onOpen={() => setSelectedStoreId(store.id)}/>
        )}</div>
        : <div className="empty-state">No seller boutiques are visible yet. Check back when sellers publish their shops.</div>}
    </>}

    {mode === 'following' && <>
      <div className="feed-heading"><div><span className="eyebrow">YOUR COMMUNITY</span><h2>Fresh from your shops.</h2></div><span className="feed-count">{followedStores.length} followed</span></div>
      {visibleProducts.length
        ? <div className="social-product-grid">{visibleProducts.map(product =>
          <ProductTile key={product.id} product={product}
            onOpen={() => onOpenProduct(product)} onBuy={() => onBuy(product)}
            saved={saved.includes(product.id)} onSave={() => onToggleSaved(product.id)}/>
        )}</div>
        : <div className="empty-state">You haven't followed a shop yet, or your followed shops have no products on this page. Explore Stores to find boutiques you like.</div>}
    </>}

    {mode === 'reels' && <>
      <div className="feed-heading"><div><span className="eyebrow">A LITTLE INSPIRATION</span><h2>Scroll. Discover. Love.</h2></div></div>
      {visibleProducts.length
        ? <div className="social-reel-feed">{products.map(product =>
          <article className="social-reel" key={product.id}>
            <button className="social-reel-media" onClick={() => onOpenProduct(product)}>
              <img src={assetUrl(product.imageUrl)} alt={product.name} loading="lazy"/>
              <span className="social-reel-overlay"><span className="eyebrow">DISCOVER ON PINMARKET</span><strong>{product.name}</strong><b>{money(product.price)}</b></span>
            </button>
            <div className="social-reel-actions">
              <span><Store size={14}/> {product.owner?.seller?.shopName || product.owner?.name}</span>
              <button onClick={() => onToggleSaved(product.id)} aria-label="Save product"><Heart size={20} fill={saved.includes(product.id) ? 'currentColor' : 'none'}/></button>
              <button className="dark-btn" onClick={() => onBuy(product)}>Buy on WhatsApp <ArrowUpRight size={15}/></button>
            </div>
          </article>
        )}</div>
        : <div className="empty-state">No products to discover yet.</div>}
      <p className="social-preview-note">This is a photo-based discovery feed. Video posts and playback are not available in this frontend release.</p>
    </>}
  </main>
}
