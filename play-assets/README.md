# Play assets

Ready-to-upload graphics for Spendly.

```
play-assets/
├── icon-512.png                  512×512, 32-bit PNG (RGBA)
├── feature-graphic-1024x500.png  1024×500 PNG, no transparency
├── listing.md                    Store text, declarations, release notes
└── screenshots/
    ├── 01-home.png               1080×1920 (9:16)
    ├── 02-insights.png           1080×1920 (9:16)
    ├── 03-add-expense.png        1080×1920 (9:16)
    └── 04-settings.png           1080×1920 (9:16)
```

The screenshots use demo data (December 2026, ₹20,000 budget) captured from the
app and composed on a branded 9:16 canvas.

## Upload order

1. **Icon** → App icon
2. **Feature graphic** → Feature graphic
3. **Screenshots** → Phone screenshots, in numeric order

## Privacy policy

`docs/privacy-policy.html` is a self-contained policy page. Replace the
`your-email@example.com` placeholder, push the repository to GitHub, then enable
Pages with the `/docs` folder as the source. The URL becomes:

```
https://YOUR-GITHUB-USERNAME.github.io/REPO/privacy-policy.html
```

## Before uploading

- Decide whether `com.debas.spendly` is the final package name; it cannot change later.
- Back up `app/upload-keystore.jks` and the password in `keystore.properties`.
- Use `play-assets/listing.md` for the listing text and App content answers.
