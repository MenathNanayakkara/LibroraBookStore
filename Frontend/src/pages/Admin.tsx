import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Users, Plus, RefreshCw } from "lucide-react";
import { User } from "@/types/common";
import { UserDialog } from "@/components/admin/UserDialog";
import { UserTable } from "@/components/admin/UserTable";
import { toast } from "@/hooks/use-toast";
import { useApi } from "@/hooks/useApi";
import { apiService } from "@/services/api";

const Admin = () => {
  const [users, setUsers] = useState<User[]>([]);
  const [userDialogOpen, setUserDialogOpen] = useState(false);
  const [editingUser, setEditingUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(false);

  // Fetch users from backend
  const { data: fetchedUsers, loading: usersLoading, error: usersError, execute: fetchUsers } = useApi(
    () => apiService.getUsers(),
    { immediate: true }
  );

  useEffect(() => {
    if (fetchedUsers) {
      setUsers(fetchedUsers);
    }
  }, [fetchedUsers]);

  const metrics = [
    { label: "Total Users", value: users.length, icon: Users, color: "text-blue-500" },
  ];

  const handleCreateUser = async (data: Partial<User>) => {
    setLoading(true);
    try {
      const newUser = await apiService.createUser(data);
      setUsers([...users, newUser]);
      setUserDialogOpen(false);
      toast({ title: "User Created", description: "New user has been added successfully." });
    } catch (error) {
      console.error("Error creating user:", error);
      toast({
        title: "Error",
        description: "Failed to create user. Please try again.",
        variant: "destructive"
      });
    } finally {
      setLoading(false);
    }
  };

  const handleEditUser = async (data: Partial<User>) => {
    if (!editingUser) return;

    console.log("Updating user:", editingUser.id, "with data:", data);
    setLoading(true);
    try {
      const updatedUser = await apiService.updateUser(editingUser.id, data);
      console.log("User updated successfully:", updatedUser);
      setUsers(users.map((u) => u.id === editingUser.id ? updatedUser : u));
      setEditingUser(null);
      setUserDialogOpen(false);
      toast({ title: "User Updated", description: "User has been updated successfully." });
    } catch (error) {
      console.error("Error updating user:", error);
      toast({
        title: "Error",
        description: "Failed to update user. Please try again.",
        variant: "destructive"
      });
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteUser = async (id: string) => {
    setLoading(true);
    try {
      await apiService.deleteUser(parseInt(id));
      setUsers(users.filter((u) => u.id !== parseInt(id)));
      toast({ title: "User Deleted", description: "User has been removed from the system." });
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to delete user. Please try again.",
        variant: "destructive"
      });
    } finally {
      setLoading(false);
    }
  };

  const handleRefreshUsers = () => {
    fetchUsers();
  };

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-card">
        <div className="container mx-auto px-6 py-6">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold">Admin Dashboard</h1>
              <p className="text-muted-foreground mt-1">
                Manage users and system settings
              </p>
            </div>
            <div className="flex gap-2">
              <Button onClick={handleRefreshUsers} variant="outline" className="gap-2" disabled={usersLoading}>
                <RefreshCw className={`h-4 w-4 ${usersLoading ? 'animate-spin' : ''}`} />
                Refresh Users
              </Button>
            </div>
          </div>
        </div>
      </header>

      <main className="container mx-auto px-6 py-8 space-y-8">

        <section>
          <h2 className="text-2xl font-semibold mb-4">Overview</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            {metrics.map((metric, index) => (
              <Card key={index}>
                <CardContent className="pt-6">
                  <div className="flex items-center justify-between">
                    <div>
                      <p className="text-sm text-muted-foreground">{metric.label}</p>
                      <h3 className="text-3xl font-bold mt-2">{metric.value}</h3>
                    </div>
                    <metric.icon className={`h-12 w-12 ${metric.color}`} />
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        </section>

        <section>
          <div className="space-y-4">
            <div className="flex justify-between items-center">
              <h2 className="text-2xl font-semibold">User Management</h2>
              <Button
                onClick={() => { setEditingUser(null); setUserDialogOpen(true); }}
                className="gap-2"
                disabled={loading}
              >
                <Plus className="h-5 w-5" />
                Add User
              </Button>
            </div>

            {usersError && (
              <div className="mb-4 p-4 border border-red-200 rounded-lg bg-red-50 text-red-700">
                Error loading users: {usersError}
              </div>
            )}
            {usersLoading ? (
              <div className="flex items-center justify-center py-8">
                <RefreshCw className="h-6 w-6 animate-spin mr-2" />
                Loading users...
              </div>
            ) : (
              <UserTable
                users={users}
                onEdit={(user) => { setEditingUser(user); setUserDialogOpen(true); }}
                onDelete={handleDeleteUser}
              />
            )}
          </div>
        </section>
      </main>

      <UserDialog
        open={userDialogOpen}
        onOpenChange={setUserDialogOpen}
        onSave={editingUser ? handleEditUser : handleCreateUser}
        user={editingUser}
      />
    </div>
  );
};

export default Admin;
