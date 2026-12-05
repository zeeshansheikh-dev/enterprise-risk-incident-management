document.getElementById("loginForm")
  .addEventListener("submit", async function (event) {

    event.preventDefault();

    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;

    const errorMessage = document.getElementById("errorMessage");
    const loginButton = document.getElementById("loginButton");

    errorMessage.textContent = "";
    loginButton.disabled = true;
    loginButton.textContent = "Signing in...";

    try {
      const response = await apiRequest("/auth/login", {
        method: "POST",
        body: JSON.stringify({ email, password })
      });

      if (!response.ok) {
        throw new Error("Invalid email or password");
      }

      const data = await response.json();

      const token = data.token || data.accessToken;

      if (!token) {
        throw new Error("Login succeeded, but no JWT was returned.");
      }

      if (!data.role) {
        throw new Error("User role was not returned.");
      }

      // Store authentication information
      sessionStorage.setItem("erims_token", token);
      sessionStorage.setItem("erims_role", data.role);
      sessionStorage.setItem("erims_name", data.name || email);

      window.location.href = "pages/dashboard.html";

    } catch (error) {
      errorMessage.textContent = error.message;
    } finally {
      loginButton.disabled = false;
      loginButton.textContent = "Sign In";
    }
});