# Module 10 — HTML5, CSS3, and Bootstrap 5

## Learning Outcome
Create semantic, accessible, and responsive web pages using HTML, CSS, and Bootstrap.

## 1. Core Notes

- **HTML** creates the structure of a web page.
- Semantic elements such as `header`, `nav`, `main`, `section`, `article`, and `footer` explain the purpose of content.
- Forms use labels and input types. Attributes such as `required`, `min`, and `max` provide basic browser validation. Server-side validation is also required.
- A `div` is a general block container and a `span` is a general inline container.
- The CSS box model contains content, padding, border, and margin.
- **Flexbox** is useful for arranging items in one direction.
- **CSS Grid** is useful for arranging items in rows and columns.
- Responsive design adjusts a page to different screen sizes using flexible layouts and media queries.
- **Bootstrap 5** provides ready-made grid, buttons, cards, navigation bars, and form styles.
- Accessibility includes labels, keyboard support, good color contrast, alternative text, and correct heading order.

## 2. Practical — Responsive Student Profile Card

Save this as `index.html` and open it in a browser.

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Profile</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>
<body>
    <header class="bg-primary text-white p-3">
        <nav class="container" aria-label="Main navigation">
            <h1 class="h4 mb-0">Student Portal</h1>
        </nav>
    </header>

    <main class="container py-4">
        <div class="row">
            <section class="col-12 col-md-6">
                <article class="card p-3 shadow-sm">
                    <h2 class="h4">Student Profile</h2>
                    <p><strong>Name:</strong> Asha</p>
                    <p><strong>Programme:</strong> Computer Science</p>
                    <p><strong>Year:</strong> Final Year</p>
                </article>
            </section>
        </div>
    </main>

    <footer class="text-center p-3">
        <p>Student Portal</p>
    </footer>
</body>
</html>
```

**Explanation:** The Bootstrap class `col-12` makes the section full width on small screens. `col-md-6` makes it half width on medium and larger screens.

## 3. Student Lab Exercises — Solutions

### Exercise 1: Create a form with name, email, and date fields

```html
<form class="container mt-4">
    <div class="mb-3">
        <label for="name" class="form-label">Name</label>
        <input type="text" id="name" class="form-control" required>
    </div>

    <div class="mb-3">
        <label for="email" class="form-label">Email</label>
        <input type="email" id="email" class="form-control" required>
    </div>

    <div class="mb-3">
        <label for="joiningDate" class="form-label">Joining Date</label>
        <input type="date" id="joiningDate" class="form-control" required>
    </div>

    <button type="submit" class="btn btn-primary">Submit</button>
</form>
```

### Exercise 2: Use Flexbox to center a navigation bar

```html
<nav class="navigation">
    <a href="#">Home</a>
    <a href="#">About</a>
    <a href="#">Contact</a>
</nav>
```

CSS:

```css
.navigation {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 20px;
    padding: 15px;
}
```

### Exercise 3: Use Grid for a two-column layout that becomes one column on mobile

```html
<div class="layout">
    <section>First Column</section>
    <section>Second Column</section>
</div>
```

CSS:

```css
.layout {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 16px;
}

@media (max-width: 600px) {
    .layout {
        grid-template-columns: 1fr;
    }
}
```

## 4. Quick Knowledge Check — Answers

1. **Why is a label important for a form input?**  
   A label explains what the input is for and helps screen-reader users. Clicking the label can also focus the related input.

2. **When would you choose Grid over Flexbox?**  
   Use Grid when arranging content in both rows and columns. Use Flexbox mainly for one-dimensional layouts.

3. **What does the Bootstrap `col-md-6` class indicate?**  
   It uses 6 of the 12 grid columns (half the row) at the medium breakpoint and above.

**Result:** Semantic HTML, CSS, and Bootstrap help create responsive and accessible web pages.
