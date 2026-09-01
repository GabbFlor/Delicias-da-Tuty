import { Suspense } from "react";
import LoginContent from "./LoginContent";

export const metadata = {
  title: "Login | Delícias da Tuty",
};

export default function LoginPage() {
  return (
    <>
      <link
        rel="stylesheet"
        href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
      />
      <Suspense fallback={null}>
        <LoginContent />
      </Suspense>
    </>
  );
}
