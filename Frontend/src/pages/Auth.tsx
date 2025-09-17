import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { useAuth } from "@/contexts/AuthContext";
import { toast } from "@/hooks/use-toast";
import { BookOpen } from "lucide-react";

type AppRole = 'customer' | 'admin' | 'super_admin' | 'manager' | 'inventory_staff' | 'sales_staff' | 'support_staff' | 'marketing_staff';

const Auth = () => {
  const navigate = useNavigate();
  const { signUp, signIn, user } = useAuth();
  const [loading, setLoading] = useState(false);

  // Signup form
  const [signupUsername, setSignupUsername] = useState("");
  const [signupEmail, setSignupEmail] = useState("");
  const [signupPassword, setSignupPassword] = useState("");
  const [signupAccountType, setSignupAccountType] = useState<AppRole>("customer");
  const [signupFullName, setSignupFullName] = useState("");
  const [signupPhoneNumber, setSignupPhoneNumber] = useState("");
  const [signupAddress, setSignupAddress] = useState("");

  // Login form
  const [loginIdentifier, setLoginIdentifier] = useState("");
  const [loginPassword, setLoginPassword] = useState("");

  // Redirect if already logged in
  if (user) {
    // Redirect based on user type to their first navigation page
    const userType = user.userType?.toLowerCase();
    if (userType === 'admin' || userType === 'super_admin' || userType === 'manager') {
      navigate("/admin");
    } else if (userType === 'inventory_staff') {
      navigate("/inventory");
    } else if (userType === 'marketing_staff') {
      navigate("/marketing");
    } else if (userType === 'sales_staff') {
      navigate("/sales");
    } else if (userType === 'support_staff') {
      navigate("/support");
    } else {
      navigate("/"); // Default for customer
    }
    return null;
  }

  const handleSignUp = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!signupUsername.trim()) {
      toast({ title: "Error", description: "Please enter a username", variant: "destructive" });
      return;
    }

    if (!signupEmail.trim()) {
      toast({ title: "Error", description: "Please enter an email", variant: "destructive" });
      return;
    }

    if (!signupPassword.trim()) {
      toast({ title: "Error", description: "Please enter a password", variant: "destructive" });
      return;
    }

    if (signupPassword.length < 6) {
      toast({ title: "Error", description: "Password must be at least 6 characters long", variant: "destructive" });
      return;
    }

    // Validate customer-specific fields
    if (signupAccountType === 'customer') {
      if (!signupFullName.trim()) {
        toast({ title: "Error", description: "Please enter your full name", variant: "destructive" });
        return;
      }
      if (!signupPhoneNumber.trim()) {
        toast({ title: "Error", description: "Please enter your phone number", variant: "destructive" });
        return;
      }
      // Validate phone number - must be exactly 10 digits
      const phoneDigits = signupPhoneNumber.replace(/\D/g, '');
      if (phoneDigits.length !== 10) {
        toast({ title: "Error", description: "Phone number must be exactly 10 digits", variant: "destructive" });
        return;
      }
      if (!signupAddress.trim()) {
        toast({ title: "Error", description: "Please enter your address", variant: "destructive" });
        return;
      }
    }

    setLoading(true);
    const { error } = await signUp(signupUsername, signupEmail, signupPassword, signupAccountType, signupFullName, signupPhoneNumber, signupAddress);
    setLoading(false);

    if (error) {
      toast({ title: "Signup Failed", description: error.message, variant: "destructive" });
    } else {
      toast({ title: "Success", description: "Account created successfully! You are now logged in." });
      // Redirect based on account type
      if (signupAccountType === 'admin' ||
          signupAccountType === 'super_admin' ||
          signupAccountType === 'manager') {
        navigate("/admin");
      } else {
        navigate("/");
      }
    }
  };

  const handleSignIn = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    const { error, user: loggedInUser } = await signIn(loginIdentifier, loginPassword);
    setLoading(false);

    if (error) {
      toast({ title: "Login Failed", description: error.message, variant: "destructive" });
    } else {
      toast({ title: "Success", description: "Logged in successfully!" });
      // Redirect based on user type to their first navigation page
      const userType = loggedInUser?.userType?.toLowerCase();
      if (userType === 'admin' || userType === 'super_admin' || userType === 'manager') {
        navigate("/admin");
      } else if (userType === 'inventory_staff') {
        navigate("/inventory");
      } else if (userType === 'marketing_staff') {
        navigate("/marketing");
      } else if (userType === 'sales_staff') {
        navigate("/sales");
      } else if (userType === 'support_staff') {
        navigate("/support");
      } else {
        navigate("/"); // Default for customer
      }
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-primary/10 via-background to-secondary/10 p-4">
      <Card className="w-full max-w-md">
        <CardHeader className="space-y-1 flex flex-col items-center">
          <BookOpen className="h-12 w-12 text-primary mb-2" />
          <CardTitle className="text-2xl font-bold">Librora</CardTitle>
          <CardDescription>Sign in to your account or create a new one</CardDescription>
        </CardHeader>
        <CardContent>
          <Tabs defaultValue="login" className="w-full">
            <TabsList className="grid w-full grid-cols-2">
              <TabsTrigger value="login">Login</TabsTrigger>
              <TabsTrigger value="signup">Sign Up</TabsTrigger>
            </TabsList>

            <TabsContent value="login">
              <form onSubmit={handleSignIn} className="space-y-4">
                <div className="space-y-2">
                  <Label htmlFor="login-identifier">Username or Email</Label>
                  <Input
                    id="login-identifier"
                    type="text"
                    placeholder="username or your@email.com"
                    value={loginIdentifier}
                    onChange={(e) => setLoginIdentifier(e.target.value)}
                    required
                  />
                </div>
                <div className="space-y-2">
                  <Label htmlFor="login-password">Password</Label>
                  <Input
                    id="login-password"
                    type="password"
                    placeholder="••••••••"
                    value={loginPassword}
                    onChange={(e) => setLoginPassword(e.target.value)}
                    required
                  />
                </div>
                <Button type="submit" className="w-full" disabled={loading}>
                  {loading ? "Logging in..." : "Login"}
                </Button>
              </form>
            </TabsContent>

            <TabsContent value="signup">
              <form onSubmit={handleSignUp} className="space-y-4">
                <div className="space-y-2">
                  <Label htmlFor="signup-username">Username</Label>
                  <Input
                    id="signup-username"
                    type="text"
                    value={signupUsername}
                    onChange={(e) => setSignupUsername(e.target.value)}
                    required
                  />
                </div>
                <div className="space-y-2">
                  <Label htmlFor="signup-email">Email</Label>
                  <Input
                    id="signup-email"
                    type="email"
                    placeholder="your@email.com"
                    value={signupEmail}
                    onChange={(e) => setSignupEmail(e.target.value)}
                    required
                  />
                </div>
                {signupAccountType === 'customer' && (
                  <>
                    <div className="space-y-2">
                      <Label htmlFor="signup-fullname">Full Name</Label>
                      <Input
                        id="signup-fullname"
                        type="text"
                        value={signupFullName}
                        onChange={(e) => setSignupFullName(e.target.value)}
                        required={signupAccountType === 'customer'}
                      />
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor="signup-phone">Phone Number</Label>
                      <Input
                        id="signup-phone"
                        type="tel"
                        value={signupPhoneNumber}
                        onChange={(e) => {
                          // Only allow digits and limit to 10 characters
                          const value = e.target.value.replace(/\D/g, '').slice(0, 10);
                          setSignupPhoneNumber(value);
                        }}
                        maxLength={10}
                        required={signupAccountType === 'customer'}
                      />
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor="signup-address">Address</Label>
                      <Input
                        id="signup-address"
                        type="text"
                        placeholder="123 Main St, City, Country"
                        value={signupAddress}
                        onChange={(e) => setSignupAddress(e.target.value)}
                        required={signupAccountType === 'customer'}
                      />
                    </div>
                  </>
                )}
                <div className="space-y-2">
                  <Label htmlFor="signup-password">Password</Label>
                  <Input
                    id="signup-password"
                    type="password"
                    placeholder="••••••••"
                    value={signupPassword}
                    onChange={(e) => setSignupPassword(e.target.value)}
                    required
                    minLength={6}
                  />
                  <p className="text-xs text-muted-foreground">Password must be at least 6 characters long</p>
                </div>
                <div className="space-y-2">
                  <Label htmlFor="signup-account-type">Account Type</Label>
                  <Select value={signupAccountType} onValueChange={(value: AppRole) => setSignupAccountType(value)}>
                    <SelectTrigger>
                      <SelectValue placeholder="Select account type" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="customer">Customer</SelectItem>
                      <SelectItem value="admin">Admin</SelectItem>
                      <SelectItem value="inventory_staff">Inventory Staff</SelectItem>
                      <SelectItem value="sales_staff">Sales Staff</SelectItem>
                      <SelectItem value="support_staff">Support Staff</SelectItem>
                      <SelectItem value="marketing_staff">Marketing Staff</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <Button type="submit" className="w-full" disabled={loading}>
                  {loading ? "Creating Account..." : "Create Account"}
                </Button>
              </form>
            </TabsContent>
          </Tabs>
        </CardContent>
      </Card>
    </div>
  );
};

export default Auth;
