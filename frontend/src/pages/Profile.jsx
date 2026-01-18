import { useAuth } from "../context/AuthContext";
import "./Profile.css";

export default function Profile() {
  const { user, logout } = useAuth();

  if (!user) {
    return null;
  }

  return (
    <div className="container">
      <h1 className="page-title">My Profile</h1>

      <div className="profile-card">
        <div className="profile-header">
          <div className="profile-avatar">
            {user.firstName?.charAt(0)}
            {user.lastName?.charAt(0)}
          </div>
          <div className="profile-info">
            <h2 className="profile-name">
              {user.firstName} {user.lastName}
            </h2>
            <p className="profile-email">{user.email}</p>
          </div>
        </div>

        <div className="profile-details">
          <div className="detail-row">
            <span className="detail-label">Username:</span>
            <span className="detail-value">{user.username}</span>
          </div>

          <div className="detail-row">
            <span className="detail-label">Email:</span>
            <span className="detail-value">{user.email}</span>
          </div>

          <div className="detail-row">
            <span className="detail-label">Roles:</span>
            <span className="detail-value">
              {user.roles?.map((role) => (
                <span key={role} className="role-badge">
                  {role.replace("ROLE_", "")}
                </span>
              ))}
            </span>
          </div>

          <div className="detail-row">
            <span className="detail-label">Member Since:</span>
            <span className="detail-value">
              {new Date(user.createdAt).toLocaleDateString()}
            </span>
          </div>

          {user.lastLoginAt && (
            <div className="detail-row">
              <span className="detail-label">Last Login:</span>
              <span className="detail-value">
                {new Date(user.lastLoginAt).toLocaleString()}
              </span>
            </div>
          )}
        </div>

        <div className="profile-actions">
          <button onClick={logout} className="btn btn-danger">
            Logout
          </button>
        </div>
      </div>
    </div>
  );
}
