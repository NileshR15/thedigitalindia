# The Digital India — Website + Admin Panel

> **Homepage is the exact exported website, unchanged.**
> `src/main/resources/static/index.html` is a byte-identical copy of the
> approved site export (assets inlined) and is served as-is at `/`.
> Do not edit it unless you want the homepage to change.
> Admin panel is at `/admin` (login in `application.properties`,
> change the password before going live).
> Run: `mvn spring-boot:run` then open http://localhost:8080/

A complete business website for **The Digital India** (thedigitalindia.com), built with
**Java 17 + Spring Boot 3 + Thymeleaf + Spring Security + Spring Data JPA (H2)**.

Branding uses the new glass logo 9 (circular frosted-glass "D" emblem with
India map pin and signal rings, cyan/teal/emerald): full lockup
`static/images/logo.png` in the footer and admin login, emblem
`static/images/logo-emblem.png` beside a spaced-capitals "THE DIGITAL INDIA"
wordmark in the header and admin topbar, and the emblem as favicon
(`static/images/favicon.png`).
All company details —
services, phone/WhatsApp +91 7066660010, info@thedigitalindia.com, and the Vasai (E),
Mumbai address — are kept exactly as published on https://thedigitalindia.com.

The public site and admin panel have a premium glassmorphism ("glass type") theme —
frosted-glass translucent cards, navbar and buttons with backdrop blur over a rich
gradient mesh (logo kept as-is) — plus a services section
loaded from the database, and a contact form that saves customer enquiries (leads).
The **admin panel** lets you add/edit/delete services, read enquiry leads, and change
the homepage headline and contact details — no coding needed. All changes are stored
in the database and stay saved after restarts.

**Change Look button:** a small floating "Change Look" button (with 3 dots
showing the current theme) sits above the floating WhatsApp Us button
(bottom-right), matching the Space website. Each tap cycles only 3 themes —
1 Blue-Violet Glass (default), 2 Vaporwave Pastel (pastel pink/lavender sky,
peach sun, purple-pink grid, dark plum text) and 3 Cyan Teal (deep ocean
navy, cyan/teal/emerald glass). Like the Space website, the theme is not saved — reloading the page resets
to Blue-Violet Glass.

**Synced with the Space website:** same 3 themes and Change Look button,
floating glass header bar with circular animated D emblem + THE DIGITAL INDIA /
thedigitalindia.com and HOME / ABOUT / SERVICE / CONTACT US links plus a
gradient Get a Quote button, hero side-by-side like Space (text left, image card right with logo caption),
"One Partner, Every Channel" Messaging/Marketing cards with photos, about photo — all Space-sized, not huge, service filter pills
(All Services / SMS Services / Messaging & More / Digital Marketing) over 19 seeded
services (incl. CRM Solutions, Contact Center, Project Development,
Website & App Development), and a Get a Quote form that saves the enquiry to
the database and can also send it on WhatsApp or by email. Existing
databases are migrated automatically on startup (missing services added,
categories backfilled) — no need to delete the data folder.

**Glossy mouse:** on desktop, a small round frosted-glass ring with a slowly
rotating shine arc, a small glossy dot and a soft trailing glow (kept
subtle) follows the mouse (theme-coloured, grows on links/buttons,
shrinks on click). Boxes/cards shine a little on hover — a soft highlight
follows the mouse inside the box with a gentle theme-coloured border glow.
The normal cursor stays visible; the effects are off on touch devices and
for reduced-motion users.

**Animated logo:** the logo emblem gently floats with expanding signal rings
and a periodic glossy shine sweep (header, footer, admin topbar and login;
theme-coloured). Images kept as in Space: hero card right side, about/messaging/marketing photos Space-sized. Reveal-on-scroll
fade/slide and floating glass bubbles in the hero background remain.
Animations use transform/opacity only and are disabled for reduced-motion users.


## Prerequisites

- **JDK 17 or newer** — https://adoptium.net
- **Maven 3.9+** — https://maven.apache.org/download.cgi
  (Check with `java -version` and `mvn -version`.)

## How to run

```bash
cd thedigitalindia-springboot
mvn spring-boot:run
```

Then open:

| Page | URL |
|---|---|
| Website | http://localhost:8080 |
| Admin panel | http://localhost:8080/admin |

To build a deployable JAR instead:

```bash
mvn clean package
java -jar target/thedigitalindia-1.0.0.jar
```

## Admin login

- **Username:** `admin`
- **Password:** (set via APP_ADMIN_PASSWORD)

> ⚠️ **Change the password before putting the site online.**
> Edit `src/main/resources/application.properties`:
>
> ```properties
> app.admin.username=admin
> app.admin.password=your-strong-password
> ```
>
> Then restart the app. (For extra safety on a server, pass them as environment
> variables instead: `APP_ADMIN_USERNAME` / `APP_ADMIN_PASSWORD` — Spring maps these
> automatically if you rename the properties, or use `--app.admin.password=...` on the
> command line.)

## What the admin can do

- **Dashboard** — counts of services and enquiries, latest leads.
- **Services** — add, edit, delete and reorder the service cards shown on the homepage
  (Bulk SMS, OTP SMS, Transactional SMS, Voice SMS, Bulk Email, Digital Marketing are
  seeded on first run).
- **Enquiries** — every lead from the contact form, newest first; delete when done.
- **Site Settings** — homepage headline/sub-headline, phone, email and address.

## Project structure

```
thedigitalindia-springboot/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/thedigitalindia/
    │   ├── TheDigitalIndiaApplication.java   # main class
    │   ├── config/
    │   │   ├── SecurityConfig.java           # admin login & route protection
    │   │   └── DataSeeder.java               # seeds services + settings on first run
    │   ├── controller/
    │   │   ├── HomeController.java           # public site + enquiry form
    │   │   └── AdminController.java          # /admin panel
    │   ├── model/                            # ServiceItem, Enquiry, SiteSettings
    │   └── repository/                       # Spring Data JPA repositories
    └── resources/
        ├── application.properties            # port, database, admin credentials
        ├── templates/                        # index.html + admin/*.html (Thymeleaf)
        └── static/                           # css/, js/main.js, images/
```

## Database

By default the app uses an **H2 file database** stored in `./data/` next to where you
run it, so admin changes persist between restarts. Delete the `data` folder to reset
everything back to the seeded defaults.

### Switching to MySQL for production

1. Add the MySQL driver to `pom.xml`:
   ```xml
   <dependency>
       <groupId>com.mysql</groupId>
       <artifactId>mysql-connector-j</artifactId>
       <scope>runtime</scope>
   </dependency>
   ```
2. Create a database: `CREATE DATABASE thedigitalindia;`
3. Change `application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/thedigitalindia?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Asia/Kolkata
   spring.datasource.username=your_mysql_user
   spring.datasource.password=your_mysql_password
   spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
   spring.jpa.hibernate.ddl-auto=update
   ```

## Deploying

Run the JAR on any VPS / cloud server with Java 17, put it behind your domain
(thedigitalindia.com) with Nginx or Caddy as a reverse proxy to port 8080, and enable
HTTPS (e.g. free Let's Encrypt certificates). Remember to change the admin password
and, ideally, switch to MySQL first.

## Troubleshooting: #service section not showing properly
- Use the latest ZIP, stop the old app (Ctrl+C), unzip to a fresh folder (or replace the files), then run `mvn spring-boot:run` again.
- Hard-refresh the browser with **Ctrl+F5** so old CSS/JS is not used from cache.
- If the services cards are empty, stop the app, delete the old `data` folder next to the project (old/empty H2 database), and run again — the 19 default services are re-seeded automatically on startup. Check the console log line `DataSeeder: ... service(s) already in database`.
- Anchor links (#home, #about, #service, #contact, #quote) account for the sticky navbar via `scroll-margin-top`, and reveal animations have a safety fallback so cards can never stay invisible.

> Note: binary images are not in this repo; the homepage `index.html` has images embedded. Set `APP_ADMIN_PASSWORD` env var before running admin.
