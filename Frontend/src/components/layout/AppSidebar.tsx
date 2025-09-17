import { NavLink } from "react-router-dom";
import {
  BookOpen,
  Users,
  Package,
  Megaphone,
  ShoppingCart,
  MessageSquare,
  LogOut,
  User,
  Gift,
  ShoppingBag,
  CreditCard,
} from "lucide-react";
import {
  Sidebar,
  SidebarContent,
  SidebarGroup,
  SidebarGroupContent,
  SidebarGroupLabel,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
  SidebarTrigger,
  SidebarFooter,
  useSidebar,
} from "@/components/ui/sidebar";
import { useAuth } from "@/contexts/AuthContext";

type AppRole = 'customer' | 'admin' | 'inventory_staff' | 'sales_staff' | 'support_staff' | 'marketing_staff';

const roleNavigation: Record<AppRole, { title: string; url: string; icon: any }[]> = {
  customer: [
    { title: "Browse Books", url: "/", icon: BookOpen },
    { title: "My Orders", url: "/orders", icon: ShoppingBag },
    { title: "Payment History", url: "/payments/history", icon: CreditCard },
    { title: "Promotions", url: "/promotions", icon: Gift },
    { title: "Support", url: "/customer-support", icon: MessageSquare },
    { title: "My Profile", url: "/profile", icon: User },
  ],
  admin: [
    { title: "Admin Panel", url: "/admin", icon: Users },
    { title: "Payment Management", url: "/admin/payments", icon: CreditCard },
    { title: "Book Management", url: "/inventory", icon: Package },
    { title: "Marketing", url: "/marketing", icon: Megaphone },
    { title: "Sales", url: "/sales", icon: ShoppingCart },
    { title: "Support", url: "/support", icon: MessageSquare },
    { title: "My Profile", url: "/profile", icon: User },
  ],
  inventory_staff: [
    { title: "Book Management", url: "/inventory", icon: Package },
    { title: "My Profile", url: "/profile", icon: User },
  ],
  marketing_staff: [
    { title: "Marketing", url: "/marketing", icon: Megaphone },
    { title: "My Profile", url: "/profile", icon: User },
  ],
  sales_staff: [
    { title: "Sales", url: "/sales", icon: ShoppingCart },
    { title: "My Profile", url: "/profile", icon: User },
  ],
  support_staff: [
    { title: "Support", url: "/support", icon: MessageSquare },
    { title: "My Profile", url: "/profile", icon: User },
  ],
};

export function AppSidebar() {
  const { state } = useSidebar();
  const collapsed = state === "collapsed";
  const { user, userRole, signOut } = useAuth();

  const navigationRole = userRole === 'super_admin' || userRole === 'manager' ? 'admin' : userRole;
  const navigationItems = navigationRole ? roleNavigation[navigationRole] : [];

  // Get display name for the user
  const displayName = user?.customerName || user?.username || "User";

  return (
    <Sidebar collapsible="icon" className="border-r">
      <div className="flex items-center justify-between p-4 border-b">
        {!collapsed && (
          <div className="flex items-center gap-2">
            <BookOpen className="h-6 w-6 text-primary" />
            <span className="font-bold text-lg">BookStore</span>
          </div>
        )}
        <SidebarTrigger />
      </div>

      <SidebarContent>
        <SidebarGroup>
          <SidebarGroupLabel>Navigation</SidebarGroupLabel>
          <SidebarGroupContent>
            <SidebarMenu>
              {navigationItems.map((item) => (
                <SidebarMenuItem key={item.title}>
                  <SidebarMenuButton asChild tooltip={item.title}>
                    <NavLink
                      to={item.url}
                      end={item.url === "/"}
                      className={({ isActive }) =>
                        isActive
                          ? "bg-primary text-white hover:bg-primary/90"
                          : "hover:bg-accent"
                      }
                    >
                      <item.icon className="h-4 w-4" />
                      <span>{item.title}</span>
                    </NavLink>
                  </SidebarMenuButton>
                </SidebarMenuItem>
              ))}
            </SidebarMenu>
          </SidebarGroupContent>
        </SidebarGroup>
      </SidebarContent>

      <SidebarFooter>
        <SidebarMenu>
          {!collapsed && (
            <SidebarMenuItem>
              <div className="px-2 py-1 text-sm text-muted-foreground border-b mb-2">
                <div className="font-medium text-foreground">{displayName}</div>
                <div className="text-xs">{user?.email}</div>
              </div>
            </SidebarMenuItem>
          )}
          <SidebarMenuItem>
            <SidebarMenuButton onClick={signOut} tooltip="Logout">
              <LogOut className="h-4 w-4" />
              <span>Logout</span>
            </SidebarMenuButton>
          </SidebarMenuItem>
        </SidebarMenu>
      </SidebarFooter>
    </Sidebar>
  );
}
