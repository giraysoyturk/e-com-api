# E-Commerce Frontend

A modern React frontend for the E-Commerce microservices application.

## Features

### User Features

- **Authentication**: Login and Register with JWT token management
- **Product Browsing**: View all products with search and category filtering
- **Product Details**: Detailed product pages with quantity selection
- **Shopping Cart**: Add/remove products, update quantities, persist cart in localStorage
- **Checkout**: Complete order placement with shipping address and payment method
- **Order Management**: View order history and order details
- **Profile**: View user information and account details

### Admin Features

- **Product Management**: Create, edit, and delete products
- **User Management**: View all users, edit roles, and delete users

## Tech Stack

- **React 18** - UI library
- **React Router v6** - Client-side routing
- **Axios** - HTTP client for API calls
- **Vite** - Build tool and dev server
- **Context API** - State management (Auth & Cart)

## Project Structure

```
frontend/
├── src/
│   ├── components/
│   │   ├── Layout.jsx          # Main layout with header/footer
│   │   ├── ProtectedRoute.jsx  # Route guard for authenticated users
│   │   └── AdminRoute.jsx      # Route guard for admin users
│   ├── context/
│   │   ├── AuthContext.jsx     # Authentication state & methods
│   │   └── CartContext.jsx     # Shopping cart state & methods
│   ├── pages/
│   │   ├── Home.jsx            # Landing page
│   │   ├── Login.jsx           # Login page
│   │   ├── Register.jsx        # Registration page
│   │   ├── Products.jsx        # Product listing page
│   │   ├── ProductDetail.jsx   # Product details page
│   │   ├── Cart.jsx            # Shopping cart page
│   │   ├── Checkout.jsx        # Checkout page
│   │   ├── Orders.jsx          # Order history page
│   │   ├── OrderDetail.jsx     # Order details page
│   │   ├── Profile.jsx         # User profile page
│   │   └── admin/
│   │       ├── AdminProducts.jsx  # Product management
│   │       └── AdminUsers.jsx     # User management
│   ├── services/
│   │   └── api.js              # API client and endpoints
│   ├── App.jsx                 # Root component with routing
│   ├── main.jsx                # Application entry point
│   └── index.css               # Global styles
├── index.html
├── vite.config.js
└── package.json
```

## Installation

### Prerequisites

- Node.js 18+ and npm
- Backend microservices running on http://localhost:8080

### Steps

1. Navigate to the frontend directory:

```bash
cd frontend
```

2. Install dependencies:

```bash
npm install
```

3. Start the development server:

```bash
npm run dev
```

4. Open your browser and navigate to:

```
http://localhost:3000
```

## API Configuration

The frontend is configured to communicate with the backend API Gateway at `http://localhost:8080`. This is set in `src/services/api.js`:

```javascript
const API_BASE_URL = "http://localhost:8080";
```

If your backend is running on a different port, update this constant.

## Authentication Flow

1. **Register**: Create a new account at `/register`
2. **Login**: Log in at `/login` - receives JWT token
3. **Token Storage**: Token is stored in localStorage
4. **Auto-Authentication**: Token is automatically included in all API requests via Axios interceptor
5. **Auto-Logout**: If token expires (401 response), user is redirected to login

## Available Routes

### Public Routes

- `/` - Home page
- `/products` - Product listing
- `/products/:id` - Product details
- `/cart` - Shopping cart
- `/login` - Login page
- `/register` - Registration page

### Protected Routes (Requires Authentication)

- `/checkout` - Checkout process
- `/orders` - Order history
- `/orders/:id` - Order details
- `/profile` - User profile

### Admin Routes (Requires ROLE_ADMIN)

- `/admin/products` - Manage products
- `/admin/users` - Manage users

## Shopping Cart

The shopping cart:

- Persists in localStorage
- Shows item count in header badge
- Allows quantity updates
- Calculates total price
- Redirects to login if not authenticated during checkout

## Environment Variables

Create a `.env` file in the frontend directory if needed:

```env
VITE_API_BASE_URL=http://localhost:8080
```

Then update `src/services/api.js` to use:

```javascript
const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";
```

## Build for Production

```bash
npm run build
```

The build output will be in the `dist/` directory.

## Common Tasks

### Adding a New Page

1. Create the page component in `src/pages/`
2. Add the route in `src/App.jsx`
3. Add navigation link if needed

### Adding a New API Endpoint

1. Add the function in `src/services/api.js`
2. Use the function in your component

### Styling

- Each page has its own CSS file
- Global styles are in `src/index.css`
- CSS variables are defined in `:root` for consistent theming

## Troubleshooting

### CORS Errors

If you encounter CORS errors, ensure your backend has CORS enabled for `http://localhost:3000`.

### API Connection Failed

- Verify backend is running on http://localhost:8080
- Check browser console for detailed error messages
- Verify API endpoints in `src/services/api.js`

### Authentication Issues

- Clear localStorage and try logging in again
- Check token format in browser DevTools > Application > Local Storage
- Verify backend JWT configuration

## Testing User Flows

### Regular User Flow

1. Register a new account
2. Browse products
3. Add items to cart
4. Proceed to checkout
5. Complete order
6. View order history

### Admin User Flow

1. Login as admin user
2. Navigate to Admin Products
3. Create/Edit/Delete products
4. Navigate to Admin Users
5. View users and edit roles

## Screenshots

The frontend includes:

- Responsive design for mobile and desktop
- Modern UI with smooth transitions
- Clear visual feedback for all actions
- Professional color scheme and typography

## License

This project is part of the E-Commerce Microservices application.
