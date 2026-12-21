/** Common Indian brands offered for a category › subcategory (the user can type any other). */
const BRANDS: Record<string, string[]> = {
  'food/delivery': ['Zomato', 'Swiggy', 'EatSure', 'Magicpin', 'Box8', 'Faasos', "Domino's"],
  'food/grocery': ['Blinkit', 'Zepto', 'Swiggy Instamart', 'BigBasket', 'DMart', 'JioMart', 'Amazon Fresh', 'Flipkart Minutes'],
  'food/cafe': ['Starbucks', 'Third Wave Coffee', 'Blue Tokai', 'Chaayos', 'Cafe Coffee Day'],
  'food/restaurant': ["McDonald's", 'KFC', "Domino's", 'Burger King', 'Pizza Hut'],
  'shopping/online': ['Amazon', 'Flipkart', 'Meesho', 'Nykaa'],
  'shopping/clothing': ['Myntra', 'Ajio', 'Zara', 'H&M'],
  'shopping/electronics': ['Croma', 'Reliance Digital', 'Apple'],
  'travel/cab': ['Uber', 'Ola', 'Rapido'],
  'travel/flight': ['IndiGo', 'Air India', 'Akasa Air', 'Cleartrip', 'MakeMyTrip'],
  'travel/hotel': ['OYO', 'MakeMyTrip', 'Booking.com', 'Airbnb'],
  'travel/fuel': ['Indian Oil', 'HPCL', 'BPCL', 'Shell'],
  'bills/phone': ['Jio', 'Airtel', 'Vi', 'BSNL'],
  'bills/internet': ['JioFiber', 'Airtel Xstream', 'ACT Fibernet'],
  entertainment: ['Netflix', 'Spotify', 'JioHotstar', 'Prime Video', 'YouTube Premium', 'BookMyShow'],
}

export function brandSuggestions(category?: string | null, subCategory?: string | null): string[] {
  const c = (category ?? '').trim().toLowerCase()
  const s = (subCategory ?? '').trim().toLowerCase()
  return BRANDS[`${c}/${s}`] ?? BRANDS[c] ?? []
}

/** "Food › Delivery › Zomato": category, subcategory and brand, whichever are set. */
export function categoryPath(t: { category?: string | null; subCategory?: string | null; brand?: string | null }): string {
  return [t.category, t.subCategory, t.brand].filter(Boolean).join(' › ')
}
