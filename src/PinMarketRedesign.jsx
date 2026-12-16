
import React, { useState } from "react";
import {
  Search, Home, Compass, Clapperboard, MessageCircle, Bell,
  Bookmark, Plus, Heart, Send, MoreHorizontal, ShoppingBag,
  Store, Users, Settings, LayoutDashboard, Menu, X, Image,
  Play, ChevronRight, Sparkles, TrendingUp, BadgeCheck,
  Camera, Smile, ArrowUpRight, SlidersHorizontal
} from "lucide-react";
import "./PinMarketRedesign.css";

const photos = {
  shoes: "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900",
  bag: "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=900",
  chair: "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?w=900",
  watch: "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=900",
  fashion: "https://images.unsplash.com/photo-1539109136881-3be0616acf4b?w=900",
  woman: "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=900",
  sneaker: "https://images.unsplash.com/photo-1549298916-b41d501d3772?w=900",
  interior: "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?w=900",
  portrait: "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200"
};

const stories = [
  ["Your boutique", photos.portrait, true],
  ["Mira Fashion", photos.woman],
  ["Urban Sole", photos.shoes],
  ["Casa Living", photos.interior],
  ["Time & Co.", photos.watch],
  ["The Edit", photos.fashion],
  ["Luxe Bags", photos.bag],
];

const initialPosts = [
  { id: 1, shop: "Mira Fashion", handle: "@mirafashion", avatar: photos.woman, image: photos.fashion, tag: "NEW COLLECTION", caption: "A little elegance goes a long way. Discover our latest collection.", likes: 248, comments: 32, price: "35,000 FCFA", product: "Elegant summer outfit", following: true },
  { id: 2, shop: "Urban Sole", handle: "@urbansole", avatar: photos.shoes, image: photos.shoes, tag: "JUST DROPPED", caption: "Fresh steps. New arrivals now available. Which colour is your favourite?", likes: 186, comments: 18, price: "28,500 FCFA", product: "Classic street sneakers", following: false },
  { id: 3, shop: "Casa Living", handle: "@casaliving", avatar: photos.interior, image: photos.interior, tag: "HOME INSPO", caption: "Your space deserves a little more personality. Designed for everyday living.", likes: 392, comments: 41, price: "75,000 FCFA", product: "Modern home collection", following: true },
];

const products = [
  { name: "Classic Red Sneakers", shop: "Urban Sole", price: "28,500 FCFA", image: photos.sneaker, category: "Fashion" },
  { name: "Everyday Leather Bag", shop: "Luxe Bags", price: "42,000 FCFA", image: photos.bag, category: "Accessories" },
  { name: "Minimalist Watch", shop: "Time & Co.", price: "55,000 FCFA", image: photos.watch, category: "Accessories" },
  { name: "Modern Living Space", shop: "Casa Living", price: "75,000 FCFA", image: photos.chair, category: "Home" },
  { name: "Signature Outfit", shop: "Mira Fashion", price: "35,000 FCFA", image: photos.fashion, category: "Fashion" },
  { name: "Interior Inspiration", shop: "Casa Living", price: "62,000 FCFA", image: photos.interior, category: "Home" },
];

const nav = [
  ["Home", Home], ["Explore", Compass], ["Reels", Clapperboard],
  ["Messages", MessageCircle], ["Notifications", Bell],
  ["Saved", Bookmark]
];

export default function PinMarketRedesign() {
  const [page, setPage] = useState("Home");
  const [posts, setPosts] = useState(initialPosts);
  const [following, setFollowing] = useState(["Mira Fashion", "Casa Living"]);
  const [saved, setSaved] = useState([]);
  const [liked, setLiked] = useState([]);
  const [category, setCategory] = useState("All");
  const [search, setSearch] = useState("");
  const [activeStory, setActiveStory] = useState(null);
  const [modal, setModal] = useState("");
  const [mobileMenu, setMobileMenu] = useState(false);
  const [message, setMessage] = useState("");
  const [messages, setMessages] = useState(["Welcome to PinMarket 👋", "Discover products and connect with boutiques."]);
  const [notice, setNotice] = useState("");

  const notify = (text) => {
    setNotice(text);
    window.setTimeout(() => setNotice(""), 2600);
  };

  const toggleFollow = (name) => {
    setFollowing(old => old.includes(name) ? old.filter(x => x !== name) : [...old, name]);
    notify(following.includes(name) ? "Boutique unfollowed" : "You're now following this boutique!");
  };

  const toggleLike = (id) => setLiked(old => old.includes(id) ? old.filter(x => x !== id) : [...old, id]);
  const toggleSave = (id) => setSaved(old => old.includes(id) ? old.filter(x => x !== id) : [...old, id]);

  const sendMessage = () => {
    if (!message.trim()) return;
    setMessages(old => [...old, message.trim()]);
    setMessage("");
  };

  const filteredProducts = products.filter(p =>
    (category === "All" || p.category === category) &&
    (p.name + p.shop).toLowerCase().includes(search.toLowerCase())
  );

  const Sidebar = () => (
    <aside className={`pm-sidebar ${mobileMenu ? "pm-sidebar-open" : ""}`}>
      <div className="pm-brand"><span className="pm-brand-mark">P.</span><span>PINMARKET<span className="pm-brand-dot">.</span></span></div>
      <div className="pm-sidebar-label">MENU</div>
      {nav.map(([name, Icon]) => (
        <button key={name} className={`pm-nav-item ${page === name ? "active" : ""}`} onClick={() => {setPage(name);setMobileMenu(false);}}>
          <Icon size={19}/><span>{name}</span>
          {name === "Messages" && <i className="pm-nav-count">2</i>}
        </button>
      ))}
      <div className="pm-sidebar-divider"/>
      <div className="pm-sidebar-label">YOUR SPACE</div>
      <button className={`pm-nav-item ${page === "My Boutique" ? "active" : ""}`} onClick={() => setPage("My Boutique")}><Store size={19}/><span>My Boutique</span></button>
      <button className={`pm-nav-item ${page === "Seller Studio" ? "active" : ""}`} onClick={() => setPage("Seller Studio")}><LayoutDashboard size={19}/><span>Seller Studio</span></button>
      <button className={`pm-nav-item ${page === "Admin" ? "active" : ""}`} onClick={() => setPage("Admin")}><Settings size={19}/><span>Administration</span></button>
      <div className="pm-sidebar-bottom">
        <div className="pm-upgrade"><Sparkles size={19}/><strong>Make your brand shine.</strong><p>Build your boutique and grow your community.</p><button onClick={() => setPage("Seller Studio")}>Explore Seller Studio <ArrowUpRight size={14}/></button></div>
        <div className="pm-user-mini"><img src={photos.portrait}/><div><strong>Emmanuel K.</strong><small>Personal account</small></div><MoreHorizontal size={20}/></div>
      </div>
    </aside>
  );

  return (
    <div className="pm-app">
      <Sidebar/>
      {mobileMenu && <div className="pm-mobile-shade" onClick={() => setMobileMenu(false)}/>}
      <main className="pm-main">
        <header className="pm-topbar">
          <button className="pm-mobile-menu" onClick={() => setMobileMenu(true)}><Menu/></button>
          <div className="pm-search"><Search size={18}/><input value={search} onChange={e => setSearch(e.target.value)} placeholder="Search products, boutiques and inspiration..."/><kbd>⌘ K</kbd></div>
          <div className="pm-top-actions">
            <button className="pm-icon-button" onClick={() => setPage("Notifications")}><Bell size={20}/><i/></button>
            <button className="pm-icon-button" onClick={() => setPage("Messages")}><MessageCircle size={20}/></button>
            <button className="pm-create-button" onClick={() => setModal("create")}><Plus size={17}/> Create</button>
            <img className="pm-top-avatar" src={photos.portrait}/>
          </div>
        </header>

        <div className="pm-content">
          {page === "Home" && <>
            <section className="pm-welcome">
              <div><span className="pm-eyebrow">THURSDAY, DECEMBER 10</span><h1>Find your next<br/><em>favourite thing.</em></h1><p>Explore beautiful finds, discover independent boutiques and get inspired.</p><button onClick={() => setPage("Explore")}>Explore the marketplace <ArrowUpRight size={16}/></button></div>
              <div className="pm-welcome-image"><img src={photos.fashion}/><div className="pm-image-note"><Sparkles size={15}/> Curated for you</div></div>
            </section>

            <section className="pm-stories-section">
              <div className="pm-section-heading"><div><span className="pm-eyebrow">THE COMMUNITY</span><h2>Stories & updates</h2></div><button className="pm-text-link" onClick={() => setPage("Reels")}>Explore stories <ChevronRight size={15}/></button></div>
              <div className="pm-stories">
                {stories.map(([name, image, own], i) => <button className="pm-story" key={name} onClick={() => own ? setModal("story") : setActiveStory({name,image})}>
                  <div className={`pm-story-ring ${own ? "own" : ""}`}><img src={image}/>{own && <span><Plus size={16}/></span>}</div><small>{name}</small>
                </button>)}
              </div>
            </section>

            <div className="pm-feed-layout">
              <section className="pm-feed">
                <div className="pm-section-heading pm-feed-heading"><div><span className="pm-eyebrow">YOUR DAILY INSPIRATION</span><h2>Discover the feed</h2></div><button className="pm-filter-button"><SlidersHorizontal size={16}/> Filters</button></div>
                <div className="pm-feed-tabs"><button className="selected">For you</button><button onClick={() => setPage("Explore")}>Following</button><button onClick={() => setPage("Reels")}>Trending</button></div>
                {posts.map(post => <article className="pm-post" key={post.id}>
                  <div className="pm-post-head"><img src={post.avatar}/><div><strong>{post.shop} <BadgeCheck size={14} className="pm-verified"/></strong><small>{post.handle} · Douala, Cameroon</small></div><button className="pm-more"><MoreHorizontal/></button></div>
                  <div className="pm-post-image"><img src={post.image}/><span>{post.tag}</span><button className="pm-image-save" onClick={() => toggleSave(post.id)}><Bookmark size={19} fill={saved.includes(post.id) ? "currentColor" : "none"}/></button></div>
                  <div className="pm-post-actions"><div><button onClick={() => toggleLike(post.id)}><Heart size={21} fill={liked.includes(post.id) ? "#c66d60" : "none"} color={liked.includes(post.id) ? "#c66d60" : "currentColor"}/></button><button onClick={() => setPage("Messages")}><MessageCircle size={21}/></button><button onClick={() => notify("Share link copied (demo)") }><Send size={20}/></button></div><button onClick={() => toggleSave(post.id)}><Bookmark size={21} fill={saved.includes(post.id) ? "currentColor" : "none"}/></button></div>
                  <div className="pm-post-meta"><strong>{post.likes + (liked.includes(post.id) ? 1 : 0)} likes</strong><p><b>{post.shop}</b> {post.caption}</p><button onClick={() => setPage("Messages")}>View all {post.comments} comments</button><div className="pm-product-tag"><div><small>FEATURED PRODUCT</small><strong>{post.product}</strong><b>{post.price}</b></div><button onClick={() => notify("Product details preview")}>View product <ArrowUpRight size={14}/></button></div></div>
                </article>)}
              </section>
              <aside className="pm-right-rail">
                <div className="pm-profile-card"><div className="pm-profile-top"><img src={photos.portrait}/><div><strong>Emmanuel K.</strong><small>@klinstone_dev</small></div><button onClick={() => setPage("My Boutique")}>View</button></div><div className="pm-profile-stats"><div><strong>12</strong><small>Following</small></div><div><strong>08</strong><small>Saved</small></div><div><strong>03</strong><small>Posts</small></div></div></div>
                <div className="pm-suggest"><div className="pm-rail-heading"><h3>Shops to discover</h3><button onClick={() => setPage("Explore")}>See all</button></div>
                  {[["Luxe Bags",photos.bag,"Accessories"],["Time & Co.",photos.watch,"Watches"],["Casa Living",photos.interior,"Home & living"]].map(([name,img,tag])=><div className="pm-suggest-row" key={name}><img src={img}/><div><strong>{name} <BadgeCheck size={12}/></strong><small>{tag}</small></div><button className={following.includes(name) ? "is-following" : ""} onClick={() => toggleFollow(name)}>{following.includes(name) ? "Following" : "Follow"}</button></div>)}
                </div>
                <div className="pm-trending"><div className="pm-rail-heading"><h3>Trending now</h3><TrendingUp size={17}/></div><p>#CameroonFashion</p><small>2.4k posts</small><p>#NewArrivals</p><small>1.8k posts</small><p>#HomeInspiration</p><small>940 posts</small></div>
                <div className="pm-footer">About · Help · Guidelines · Privacy<br/>© 2026 PINMARKET. Made for discovery.</div>
              </aside>
            </div>
          </>}

          {page === "Explore" && <section className="pm-page-section"><span className="pm-eyebrow">FIND SOMETHING SPECIAL</span><h1>Explore <em>the marketplace.</em></h1><p className="pm-page-intro">A world of independent boutiques and beautiful finds, all in one place.</p><div className="pm-categories">{["All","Fashion","Accessories","Home","Beauty","Electronics"].map(c=><button className={category===c?"active":""} onClick={()=>setCategory(c)} key={c}>{c}</button>)}</div><div className="pm-product-grid">{filteredProducts.map((p,i)=><div className="pm-product-card" key={p.name}><div className="pm-product-image"><img src={p.image}/><button onClick={() => toggleSave(i+20)}><Bookmark size={19} fill={saved.includes(i+20)?"currentColor":"none"}/></button><span>{p.category}</span></div><div className="pm-product-info"><small>{p.shop}</small><strong>{p.name}</strong><b>{p.price}</b></div></div>)}</div></section>}

          {page === "Reels" && <section className="pm-page-section"><span className="pm-eyebrow">WATCH · DISCOVER · CONNECT</span><h1>Stories in <em>motion.</em></h1><p className="pm-page-intro">Discover what's happening inside your favourite boutiques.</p><div className="pm-reel-grid">{[photos.fashion,photos.shoes,photos.interior,photos.bag,photos.watch,photos.woman].map((img,i)=><button className="pm-reel-card" key={i} onClick={() => setActiveStory({name:["Mira Fashion","Urban Sole","Casa Living","Luxe Bags","Time & Co.","The Edit"][i],image:img})}><img src={img}/><span><Play fill="white" size={20}/></span><b>{["New collection","Fresh arrivals","Home inspiration","The everyday bag","Timeless details","Style edit"][i]}</b><small>{[124,89,204,156,74,231][i]} views</small></button>)}</div></section>}

          {page === "Messages" && <section className="pm-page-section"><span className="pm-eyebrow">YOUR CONVERSATIONS</span><h1>Good things <em>start here.</em></h1><div className="pm-chat-layout"><div className="pm-chat-list"><h3>Messages</h3>{["Mira Fashion","Urban Sole","Casa Living"].map((n,i)=><button key={n} className="pm-chat-contact"><img src={[photos.woman,photos.shoes,photos.interior][i]}/><div><strong>{n}</strong><small>Tap to open conversation</small></div><span>●</span></button>)}</div><div className="pm-chat-window"><div className="pm-chat-header"><img src={photos.woman}/><div><strong>Mira Fashion</strong><small>Business account</small></div></div><div className="pm-chat-body">{messages.map((m,i)=><div className={`pm-bubble ${i>1?"mine":""}`} key={i}>{m}</div>)}</div><div className="pm-chat-compose"><input value={message} onChange={e=>setMessage(e.target.value)} onKeyDown={e=>e.key==="Enter"&&sendMessage()} placeholder="Write a message..."/><button onClick={sendMessage}><Send size={17}/></button></div></div></div></section>}

          {page === "Saved" && <section className="pm-page-section"><span className="pm-eyebrow">YOUR COLLECTION</span><h1>Things worth <em>keeping.</em></h1><div className="pm-product-grid">{products.filter((p,i)=>saved.includes(i+20)).map(p=><div className="pm-product-card" key={p.name}><div className="pm-product-image"><img src={p.image}/></div><div className="pm-product-info"><strong>{p.name}</strong><b>{p.price}</b></div></div>)}</div>{saved.length===0&&<p className="pm-empty">Your saved collection is waiting. Explore products and tap the bookmark to save your favourites.</p>}</section>}

          {page === "Notifications" && <section className="pm-page-section"><span className="pm-eyebrow">STAY IN THE LOOP</span><h1>Your <em>updates.</em></h1><div className="pm-notification"><Bell/><div><strong>Welcome to PinMarket</strong><p>Your next discovery is just around the corner.</p><small>Just now</small></div></div><div className="pm-notification"><Heart/><div><strong>Your community is growing</strong><p>Explore new boutiques and follow the ones you love.</p><small>Today</small></div></div></section>}

          {page === "My Boutique" && <section className="pm-page-section"><span className="pm-eyebrow">YOUR SHOPPING IDENTITY</span><h1>Your personal <em>space.</em></h1><div className="pm-boutique-banner"><img src={photos.interior}/><div><img src={photos.portrait}/><h2>Emmanuel's Collection</h2><p>Discovering the things I love.</p><button onClick={()=>setPage("Explore")}>Explore products</button></div></div></section>}

          {page === "Seller Studio" && <section className="pm-page-section"><span className="pm-eyebrow">YOUR BUSINESS WORKSPACE</span><h1>Build your <em>brand.</em></h1><p className="pm-page-intro">Everything you need to manage your boutique and grow your community.</p><div className="pm-studio-stats"><div><small>PRODUCTS</small><strong>24</strong><span>Published items</span></div><div><small>SUBSCRIBERS</small><strong>186</strong><span>People following</span></div><div><small>STORIES</small><strong>08</strong><span>Active this week</span></div><div><small>ENGAGEMENT</small><strong>4.8k</strong><span>Interactions</span></div></div><div className="pm-studio-grid">{[["Products","Manage your product collection",ShoppingBag],["Create a Story","Share an update with your audience",Camera],["Publish a Reel","Show your products in motion",Clapperboard],["Subscribers","Meet your boutique community",Users],["Messages","Connect with customers",MessageCircle],["Boutique settings","Manage your shop identity",Settings]].map(([n,d,I])=><button key={n} onClick={()=>n==="Create a Story"||n==="Publish a Reel"?setModal("create"):notify(n+" section preview")}><I/><strong>{n}</strong><p>{d}</p><ArrowUpRight size={17}/></button>)}</div></section>}

          {page === "Admin" && <section className="pm-page-section"><span className="pm-eyebrow">PLATFORM MANAGEMENT</span><h1>Marketplace <em>overview.</em></h1><div className="pm-studio-stats"><div><small>CUSTOMERS</small><strong>2,480</strong><span>Registered accounts</span></div><div><small>SELLERS</small><strong>186</strong><span>Active boutiques</span></div><div><small>PRODUCTS</small><strong>3,920</strong><span>Published listings</span></div><div><small>CONTENT</small><strong>1,204</strong><span>Stories and Reels</span></div></div><div className="pm-admin-panel"><h3>Marketplace management</h3><p>Manage the platform's accounts, categories, product listings, content and notifications.</p><button onClick={()=>notify("User management preview")}>Manage accounts <ArrowUpRight size={15}/></button><button onClick={()=>notify("Product management preview")}>Review products <ArrowUpRight size={15}/></button><button onClick={()=>notify("Category management preview")}>Manage categories <ArrowUpRight size={15}/></button></div></section>}
        </div>
      </main>

      {notice && <div className="pm-toast">{notice}</div>}
      {(activeStory || modal) && <div className="pm-modal-backdrop" onClick={()=>{setActiveStory(null);setModal("");}}><div className={`pm-modal ${activeStory?"pm-story-modal":""}`} onClick={e=>e.stopPropagation()}>
        <button className="pm-modal-close" onClick={()=>{setActiveStory(null);setModal("");}}><X/></button>
        {activeStory ? <><img src={activeStory.image}/><div className="pm-story-caption"><strong>{activeStory.name}</strong><p>Discover the latest from this boutique.</p><button onClick={()=>{toggleFollow(activeStory.name);setActiveStory(null);}}>Follow boutique</button></div></> :
        <><span className="pm-eyebrow">SHARE WITH YOUR COMMUNITY</span><h2>{modal==="story"?"Create a Story":"Create something new"}</h2><p>Share a product, a moment or an update with the PinMarket community.</p><div className="pm-upload-area"><Image size={30}/><strong>Choose a photo or video</strong><small>Drag and drop or browse your files</small><input type="file" accept="image/*,video/*" onChange={()=>notify("File selected in preview")}/></div><input className="pm-caption-input" placeholder="Write a caption..."/><button className="pm-primary-wide" onClick={()=>{setModal("");notify("Your content is ready to publish when connected.");}}>Continue</button></>}
      </div></div>}
      <nav className="pm-mobile-nav">{[[Home,"Home"],[Compass,"Explore"],[Plus,"Create"],[Clapperboard,"Reels"],[MessageCircle,"Messages"]].map(([I,n])=><button key={n} onClick={()=>n==="Create"?setModal("create"):setPage(n)}><I/></button>)}</nav>
    </div>
  );
}
