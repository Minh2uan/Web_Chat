<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>App Chat - Login</title>
    <style>
        @import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

        body {
            font-family: 'Roboto', sans-serif;
            margin: 0;
            padding: 0;
            height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            background: linear-gradient(to right, #a1c4fd, #c2e9fb); 
            background-attachment: fixed;
        }

        .login-container {
            background: #fff;
            padding: 40px 50px;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.1);
            width: 350px;
            text-align: center;
        }

        .login-container h2 {
            margin-bottom: 30px;
            color: #333;
        }

        .form-group {
            margin-bottom: 20px;
        }

        .form-group input {
            width: 100%;
            padding: 12px 15px;
            border-radius: 10px;
            border: 1px solid #ccc;
            font-size: 16px;
            outline: none;
            transition: 0.3s;
        }

        .form-group input:focus {
            border-color: #4a90e2;
            box-shadow: 0 0 8px rgba(74,144,226,0.3);
        }

        .submit-btn {
            width: 100%;
            padding: 14px;
            background: #4a90e2;
            color: white;
            border: none;
            border-radius: 10px;
            font-size: 16px;
            cursor: pointer;
            font-weight: bold;
            transition: 0.3s;
        }

        .submit-btn:hover {
            background: #357ABD;
        }

        .error-message {
            color: #e74c3c;
            margin-bottom: 15px;
            font-weight: bold;
        }

        .link {
            margin-top: 15px;
        }

        .link a {
            color: #4a90e2;
            text-decoration: none;
            font-weight: bold;
        }

        
        body::before {
            content: "";
            position: fixed;
            top:0;
            left:0;
            width:100%;
            height:100%;
            background: url('https://images.pexels.com/photos/346529/pexels-photo-346529.jpeg') no-repeat center center;
            background-size: cover;
            opacity: 0.1;
            z-index: -1;
        }

        @media (max-width: 400px) {
            .login-container {
                width: 90%;
                padding: 30px 20px;
            }
        }
    </style>
</head>
<body>
    <div class="login-container">
        <h2> Web Chat</h2>

        <c:if test="${not empty error}">
            <div class="error-message">${error}</div>
        </c:if>

        <form action="login" method="post">
            <div class="form-group">
                <input type="text" name="username" placeholder="Username" value="${loginRequest.username}">
            </div>
            <div class="form-group">
                <input type="password" name="password" placeholder="Password">
            </div>
            <input type="submit" class="submit-btn" value="Login">
        </form>

        <div class="link">
            <span>Don't have an account? <a href="register">Register</a></span>
        </div>
    </div>
</body>
</html>
