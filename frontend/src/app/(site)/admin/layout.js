import Sidebar from "@/components/admin/Sidebar/Sidebar";
import Topbar from "@/components/admin/Topbar/Topbar";
import "./admin.css";

export const metadata = {
  title: "Admin | Delícias da Tuty",
};

export default function AdminLayout({ children }) {
  return (
    <div className="admin-layout">
      <Sidebar />
      <div className="admin-conteudo">
        <Topbar />
        <main>{children}</main>
      </div>
    </div>
  );
}