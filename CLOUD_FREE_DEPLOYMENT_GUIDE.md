# 🏥 Korde Multispeciality Hospital — 100% Free 24x7 Cloud Hosting Guide

Yeh guide follow karke aap **₹0 (Bilkul Free, Bina Credit Card Ke)** poori website (Frontend + Java Backend + Database) internet par live karke apne client ko de sakte hain.

---

## Step 1: Free Cloud Database Banayein (TiDB Cloud Starter — 5 GB Free)

1. **[tidbcloud.com](https://tidbcloud.com/)** par jaakar apne Google/Email account se **Sign Up** karein *(koi card nahi maangta)*.
2. **"Create Cluster"** par click karein aur **Serverless (Free Tier)** select karein (Region: Mumbai/Singapore ya jo near ho).
3. Cluster banne ke baad **"Connect"** button par click karein aur yeh 4 details note kar lein:
   - **Host** (`DB_HOST`) — e.g. `gateway01.ap-southeast-1.prod.aws.tidbcloud.com`
   - **Port** (`DB_PORT`) — `4000`
   - **Username** (`DB_USER`) — e.g. `3xYz...root`
   - **Password** (`DB_PASS`) — *(Generate Password par click karke copy karein)*
4. TiDB Cloud ke **SQL Editor** me jaakar:
   ```sql
   CREATE DATABASE IF NOT EXISTS kordehospital;
   ```
   run karein *(Optional: aap chahein to `database_schema.sql` file bhi paste kar sakte hain, warna humara app start hote hi saari tables khud bana dega!)*.

---

## Step 2: Code GitHub Par Upload Karein

1. **[github.com](https://github.com/)** par ek naya **Private/Public Repository** banayein (naam: `KordeHospital`).
2. `C:\Users\USER\eclipse-workspace\KordeHospital` folder ki saari files (`src`, `Dockerfile`, `.dockerignore`, `render.yaml`, `database_schema.sql`) GitHub par upload/push karein.

---

## Step 3: Free Hosting Deploy Karein (Render.com)

1. **[render.com](https://render.com/)** par GitHub se **Free Sign Up** karein *(no credit card)*.
2. Dashboard me **New + ➔ Web Service** par click karein aur apna `KordeHospital` repository select karein.
3. Settings me:
   - **Language / Runtime:** `Docker`
   - **Instance Type:** `Free`
   - **Health Check Path:** `/health`
4. **Environment Variables** section me neeche diye gaye values add karein:
   - `DB_HOST` = *(Step 1 wala TiDB Host)*
   - `DB_PORT` = `4000`
   - `DB_NAME` = `kordehospital`
   - `DB_USER` = *(Step 1 wala TiDB Username)*
   - `DB_PASS` = *(Step 1 wala TiDB Password)*
   - `DB_SSL` = `true`
   - `ADMIN_USER` = `admin` *(ya apni marzi ka username)*
   - `ADMIN_PASS` = `<apna-strong-password>` *(apna strong password rakhein)*
5. **"Create Web Service"** par click karein!
   - 3–4 minute me Render `Dockerfile` build karke aapki website live kar dega (jaise: `https://korde-hospital.onrender.com`).

---

## Step 4: 24x7 Always-On Rakhne Ke Liye (Free Keep-Alive)

Render free tier 15 minute bina visit ke sleep mode me chala jata hai. Isse 24 ghante awake rakhne ke liye:
1. **[cron-job.org](https://cron-job.org/)** ya **[uptimerobot.com](https://uptimerobot.com/)** par free account banayein.
2. Monitor URL me daalein: `https://aapka-render-link.onrender.com/health`
3. Interval: **Every 10 minutes** set karein.
➔ Ab aapka server 24 ghante fast aur awake rahega!

---

## 🔐 Default Admin Login URL
- Website Home: `https://aapka-render-link.onrender.com/`
- Admin Login: `https://aapka-render-link.onrender.com/admin-login.html`
- Default Credentials: `ADMIN_USER` / `ADMIN_PASS` jo aapne Render me set kiya (agar set nahi kiya to `admin` / `admin123`).
