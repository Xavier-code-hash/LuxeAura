import requests
from bs4 import BeautifulSoup
import json
import time
import random
import firebase_admin
from firebase_admin import credentials, db

# Configuration
CATEGORIES = [
    {"name": "Jewelry", "query": "women's high quality jewelry still life"},
    {"name": "Dresses", "query": "women's silk maxi dresses fashion"},
    {"name": "Bags", "query": "women's designer leather handbags"},
    {"name": "Shoes", "query": "women's luxury leather pumps"},
    {"name": "Clothing", "query": "women's premium cotton blazers"}
]

USER_AGENTS = [
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/121.0.0.0 Safari/537.36",
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36"
]

# Initialize Firebase (Requires serviceAccountKey.json)
def init_firebase():
    try:
        cred = credentials.Certificate('serviceAccountKey.json')
        firebase_admin.initialize_app(cred, {
            'databaseURL': 'https://your-project-id.firebaseio.com/'
        })
        return True
    except Exception as e:
        print(f"Firebase Init Error: {e}")
        return False

def scrape_amazon_category(category_name, query, target_count=30):
    products = []
    page = 1

    while len(products) < target_count and page <= 3:
        url = f"https://www.amazon.com/s?k={query.replace(' ', '+')}&page={page}"
        headers = {
            "User-Agent": random.choice(USER_AGENTS),
            "Accept-Language": "en-US,en;q=0.9"
        }

        try:
            response = requests.get(url, headers=headers, timeout=15)
            if response.status_code != 200:
                print(f"Failed to fetch {category_name} page {page}: {response.status_code}")
                break

            soup = BeautifulSoup(response.content, 'html.parser')
            items = soup.select("div[data-component-type='s-search-result']")

            for item in items:
                if len(products) >= target_count:
                    break

                try:
                    asin = item.get('data-asin')
                    name = item.select_one("h2 span").text.strip()
                    price_whole = item.select_one(".a-price-whole")
                    price_fraction = item.select_one(".a-price-fraction")

                    if price_whole:
                        price = float(price_whole.text.replace(',', ''))
                        if price_fraction:
                            price += float(price_fraction.text) / 100
                    else:
                        continue # Skip items without price for seed data

                    image = item.select_one("img.s-image").get('src')
                    rating = item.select_one(".a-icon-alt")
                    review_count = item.select_one(".a-size-base.s-underline-text")

                    products.append({
                        "id": f"amz_{asin}",
                        "name": name,
                        "category": category_name,
                        "price": price * 130.0, # Approximate KSh conversion
                        "material": "Imported Premium",
                        "description": f"Exquisite {category_name} curated for the Aura collection. {name}",
                        "mainImageUrl": image,
                        "rating": float(rating.text.split(' ')[0]) if rating else 4.5,
                        "reviewCount": int(review_count.text.replace(',', '')) if review_count else 0,
                        "qualityScore": random.randint(85, 100),
                        "normalizedMaterial": category_name.upper(),
                        "isVerified": True,
                        "sourceUrl": f"https://www.amazon.com/dp/{asin}"
                    })
                except Exception:
                    continue

            page += 1
            time.sleep(random.uniform(2, 5)) # Respectful delay

        except Exception as e:
            print(f"Error scraping {category_name}: {e}")
            break

    return products

def main():
    all_products = []
    print("Starting Amazon Scraper...")

    for cat in CATEGORIES:
        print(f"Scraping category: {cat['name']}...")
        cat_products = scrape_amazon_category(cat['name'], cat['query'])
        print(f"Found {len(cat_products)} products for {cat['name']}.")
        all_products.extend(cat_products)

    # Save to local seed file
    with open('seed_products_new.json', 'w', encoding='utf-8') as f:
        json.dump(all_products, f, indent=2)
    print(f"Total products saved to seed_products_new.json: {len(all_products)}")

    # Push to Firebase if configured
    if init_firebase():
        print("Updating Firebase database...")
        ref = db.reference('products')
        # Structure by ID for easy updates
        data_to_push = {p['id']: p for p in all_products}
        ref.update(data_to_push)
        print("Firebase updated successfully.")
    else:
        print("Skipping Firebase update (credentials not found or error).")

if __name__ == "__main__":
    main()
