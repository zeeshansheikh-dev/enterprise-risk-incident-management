(function () {
  const token = sessionStorage.getItem("erims_token");
  const role = sessionStorage.getItem("erims_role");
  const name = sessionStorage.getItem("erims_name");

  if (!token) {
    window.location.replace("../index.html");
    return;
  }

  function applyLayout() {
    const isAdmin = role === "ROLE_ADMIN";
    const isManager = role === "ROLE_MANAGER";
    const canManage = isAdmin || isManager;

    // Hide administrator-only navigation links.
    document.querySelectorAll(".sidebar nav a")
      .forEach(link => {
        const href = link.getAttribute("href");

        if (
          !isAdmin &&
          (href === "users.html" || href === "audit.html")
        ) {
          link.hidden = true;
          link.style.display = "none";
        }
      });

    // Display logged-in user information.
    const footer = document.querySelector(".sidebar-footer");

    if (footer) {
      footer.textContent = "";

      const username = document.createElement("div");
      username.className = "workspace-username";
      username.textContent = name || "User";

      const userRole = document.createElement("div");
      userRole.className = "workspace-role";
      userRole.textContent = role
        ? role.replace("ROLE_", "")
        : "UNKNOWN";

      footer.append(username, userRole);
    }

    // Hide elements based on role.
    document.querySelectorAll("[data-admin-only]")
      .forEach(element => {
        if (!isAdmin) {
          element.style.display = "none";
        }
      });

    document.querySelectorAll("[data-manager-only]")
      .forEach(element => {
        if (!canManage) {
          element.style.display = "none";
        }
      });
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", applyLayout);
  } else {
    applyLayout();
  }
})();