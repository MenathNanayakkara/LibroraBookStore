import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { useAuth } from "@/contexts/AuthContext";
import { toast } from "@/hooks/use-toast";
import { User, Settings } from "lucide-react";

const Profile = () => {
  const { user, userRole } = useAuth();
  const [loading, setLoading] = useState(false);

  // Customer fields
  const [fullName, setFullName] = useState("");
  const [phone, setPhone] = useState("");
  const [address, setAddress] = useState("");

  // Admin fields
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");

  useEffect(() => {
    if (user) {
      loadProfile();
    }
  }, [user]);

  const loadProfile = async () => {
    if (!user?.id) return;

    try {
      if (userRole === 'customer') {
        // Load customer profile
        const response = await fetch(`http://localhost:8080/api/customers/user/${user.id}`, {
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('auth_token')}`,
            'Content-Type': 'application/json',
          },
        });

        if (response.ok) {
          const data = await response.json();
          setFullName(data.name || "");
          setEmail(data.email || "");
          setPhone(data.phone || "");
          setAddress(data.address || "");
        } else {
          toast({ title: "Error", description: "Failed to load profile", variant: "destructive" });
        }
      } else {
        // Load admin profile from API
        const response = await fetch(`http://localhost:8080/api/users/profile/${user.id}`, {
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('auth_token')}`,
            'Content-Type': 'application/json',
          },
        });

        if (response.ok) {
          const data = await response.json();
          setUsername(data.username || "");
          setEmail(data.email || "");
        } else {
          // Fallback to user data from context if API fails
          setUsername(user.username || "");
          setEmail(user.email || "");
        }
      }
    } catch (error) {
      console.error('Failed to load profile:', error);
      // Fallback to user data from context
      if (userRole !== 'customer') {
        setUsername(user.username || "");
        setEmail(user.email || "");
      }
      toast({ title: "Error", description: "Failed to load profile", variant: "destructive" });
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);

    if (!user?.id) {
      toast({ title: "Error", description: "User not found", variant: "destructive" });
      setLoading(false);
      return;
    }

    try {
      if (userRole === 'customer') {
        // Validate phone number - must be exactly 10 digits
        if (phone && !/^\d{10}$/.test(phone.replace(/\D/g, ''))) {
          toast({ title: "Error", description: "Phone number must be exactly 10 digits", variant: "destructive" });
          setLoading(false);
          return;
        }

        // Update customer profile
        const response = await fetch(`http://localhost:8080/api/customers/user/${user.id}`, {
          method: 'PUT',
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('auth_token')}`,
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            name: fullName,
            phone,
            address,
          }),
        });

        if (response.ok) {
          toast({ title: "Success", description: "Profile updated successfully!" });
        } else {
          const errorData = await response.json();
          toast({ title: "Error", description: errorData.error || "Failed to update profile", variant: "destructive" });
        }
      } else {
        // Update admin profile
        const response = await fetch(`http://localhost:8080/api/users/profile/${user.id}`, {
          method: 'PUT',
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('auth_token')}`,
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            username: username,
            email: email,
          }),
        });

        if (response.ok) {
          toast({ title: "Success", description: "Profile updated successfully!" });
        } else {
          const errorData = await response.json();
          toast({ title: "Error", description: errorData.error || "Failed to update profile", variant: "destructive" });
        }
      }
    } catch (error) {
      console.error('Failed to update profile:', error);
      toast({ title: "Error", description: "Failed to update profile", variant: "destructive" });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-card">
        <div className="container mx-auto px-6 py-6">
          <div className="flex items-center gap-3">
            <User className="h-8 w-8 text-primary" />
            <div>
              <h1 className="text-3xl font-bold">My Profile</h1>
              <p className="text-muted-foreground mt-1">
                {userRole === 'customer'
                  ? "Manage your account settings and personal information"
                  : "Manage your account settings and profile information"
                }
              </p>
            </div>
          </div>
        </div>
      </header>

      <main className="container mx-auto px-6 py-8">
        <div className="max-w-2xl mx-auto space-y-6">
          <Card>
            <CardHeader>
              <div className="flex items-center gap-2">
                <Settings className="h-5 w-5 text-primary" />
                <CardTitle>Profile Settings</CardTitle>
              </div>
            </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit} className="space-y-4">
              {userRole === 'customer' ? (
                // Customer profile fields
                <>
                  <div className="space-y-2">
                    <Label htmlFor="fullName">Full Name</Label>
                    <Input
                      id="fullName"
                      value={fullName}
                      onChange={(e) => setFullName(e.target.value)}
                      required
                    />
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="email">Email</Label>
                    <Input
                      id="email"
                      type="email"
                      value={email}
                      disabled
                      className="bg-muted"
                    />
                    <p className="text-sm text-muted-foreground">Email cannot be changed</p>
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="phone">Phone Number</Label>
                    <Input
                      id="phone"
                      type="tel"
                      value={phone}
                      onChange={(e) => {
                        // Only allow digits and limit to 10 characters
                        const value = e.target.value.replace(/\D/g, '').slice(0, 10);
                        setPhone(value);
                      }}
                      maxLength={10}
                    />
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="address">Address</Label>
                    <Textarea
                      id="address"
                      value={address}
                      onChange={(e) => setAddress(e.target.value)}
                      placeholder="123 Main St, City, State, ZIP"
                      rows={3}
                    />
                  </div>
                </>
              ) : (
                // Admin profile fields (editable)
                <>
                  <div className="space-y-2">
                    <Label htmlFor="username">Username</Label>
                    <Input
                      id="username"
                      value={username}
                      onChange={(e) => setUsername(e.target.value)}
                      required
                    />
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="email">Email</Label>
                    <Input
                      id="email"
                      type="email"
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      required
                    />
                  </div>
                </>
              )}

              <Button
                type="submit"
                className="w-full"
                disabled={loading}
              >
                {loading ? "Saving..." : "Save Changes"}
              </Button>
            </form>
          </CardContent>
        </Card>

      </div>
      </main>
    </div>
  );
};

export default Profile;
