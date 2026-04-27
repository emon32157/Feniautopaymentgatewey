/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { Download, FolderCode, Smartphone, Database, CheckCircle2, ShieldCheck, AlertCircle } from 'lucide-react';
import { motion } from 'motion/react';

export default function App() {
  const steps = [
    { icon: <ShieldCheck className="w-5 h-5 text-indigo-400" />, text: "Firebase প্রজেক্ট তৈরি করুন" },
    { icon: <Database className="w-5 h-5 text-indigo-400" />, text: "google-services.json ডাউনলোড করুন" },
    { icon: <FolderCode className="w-5 h-5 text-indigo-400" />, text: "app/ ফোল্ডারে ফাইলটি রাখুন" },
    { icon: <Smartphone className="w-5 h-5 text-indigo-400" />, text: "APK বিল্ড করে মোবাইলে ইন্সটল করুন" },
  ];

  return (
    <div className="min-h-screen bg-[#0D0D1A] text-white font-sans selection:bg-indigo-500/30">
      <div className="max-w-4xl mx-auto px-6 py-12">
        
        {/* Header */}
        <header className="text-center mb-16 space-y-4">
          <motion.div 
            initial={{ opacity: 0, y: -20 }}
            animate={{ opacity: 1, y: 0 }}
            className="inline-flex items-center gap-2 bg-indigo-500/10 border border-indigo-500/20 px-4 py-1.5 rounded-full"
          >
            <span className="w-2 h-2 rounded-full bg-indigo-500 animate-pulse" />
            <span className="text-sm font-medium text-indigo-400 uppercase tracking-wider">Android Source Ready</span>
          </motion.div>
          
          <motion.h1 
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            transition={{ delay: 0.2 }}
            className="text-5xl md:text-6xl font-bold tracking-tight bg-gradient-to-r from-white via-indigo-100 to-indigo-300 bg-clip-text text-transparent"
          >
            Feni Studio Gateway
          </motion.h1>
          <p className="text-gray-400 text-lg max-w-2xl mx-auto">
            আপনার bKash পেমেন্ট সিস্টেম অটোমেশন করার জন্য সম্পূর্ণ এন্ড্রয়েড সোর্স কোড এখানে প্রস্তুত করা হয়েছে।
          </p>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          
          {/* Main Column */}
          <div className="md:col-span-2 space-y-6">
            
            {/* Project Structure Card */}
            <motion.section 
              initial={{ opacity: 0, x: -20 }}
              animate={{ opacity: 1, x: 0 }}
              transition={{ delay: 0.3 }}
              className="bg-[#16162A] border border-white/5 rounded-3xl p-8 relative overflow-hidden group"
            >
              <div className="absolute top-0 right-0 w-32 h-32 bg-indigo-500/5 blur-3xl rounded-full translate-x-1/2 -translate-y-1/2" />
              
              <h2 className="text-xl font-bold mb-6 flex items-center gap-3">
                <FolderCode className="text-indigo-400" />
                ফাইল স্ট্রাকচার (Ready)
              </h2>
              
              <div className="space-y-3 font-mono text-sm text-gray-400">
                <div className="flex items-center gap-2 hover:text-white transition-colors">
                  <span className="text-indigo-500">📂</span> FeniStudioGateway/
                </div>
                <div className="pl-6 space-y-2 border-l border-white/5 ml-2">
                  <div className="flex items-center gap-2 hover:text-white transition-colors">
                    <span className="text-indigo-400">📄</span> build.gradle
                  </div>
                  <div className="flex items-center gap-2 hover:text-white transition-colors font-bold text-white">
                    <span className="text-indigo-500">📂</span> app/
                  </div>
                  <div className="pl-6 border-l border-white/5 ml-2 space-y-2">
                    <div className="flex items-center gap-2 text-red-400 italic">
                      <AlertCircle className="w-4 h-4" /> google-services.json (আপনার থেকে নিতে হবে)
                    </div>
                    <div className="flex items-center gap-2 hover:text-white transition-colors">
                      <span className="text-indigo-500">📂</span> src/main/java/...
                    </div>
                  </div>
                </div>
              </div>

              <div className="mt-8">
                <button 
                  onClick={() => alert('ZIP ডাউনলোড করার জন্য ডান পাশের উপরে Settings আইকন থেকে Export to ZIP কুইক করুন।')}
                  className="w-full bg-indigo-600 hover:bg-indigo-500 text-white font-bold py-4 rounded-2xl flex items-center justify-center gap-3 transition-all active:scale-[0.98] shadow-lg shadow-indigo-600/20"
                >
                  <Download className="w-5 h-5" />
                  এখনই সোর্স কোড ডাউনলোড করুন
                </button>
              </div>
            </motion.section>

            {/* Features list */}
            <motion.div 
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              transition={{ delay: 0.5 }}
              className="grid grid-cols-2 gap-4"
            >
              {[
                "bKash SMS অটো ডিটেকশন",
                "Firebase Firestore সিঙ্ক",
                "ব্যাকগ্রাউন্ড সার্ভিস",
                "অটো রিস্টার্ট সাপোর্ট"
              ].map((f, i) => (
                <div key={i} className="bg-white/5 border border-white/5 p-4 rounded-2xl flex items-center gap-3">
                  <CheckCircle2 className="w-5 h-5 text-indigo-400 shrink-0" />
                  <span className="text-sm font-medium text-gray-300">{f}</span>
                </div>
              ))}
            </motion.div>
          </div>

          {/* Sidebar / Guide */}
          <motion.div 
            initial={{ opacity: 0, x: 20 }}
            animate={{ opacity: 1, x: 0 }}
            transition={{ delay: 0.4 }}
            className="space-y-6"
          >
            <div className="bg-[#16162A] border border-white/5 rounded-3xl p-6">
              <h3 className="text-lg font-bold mb-6">পরবর্তী পদক্ষেপসমূহ</h3>
              <div className="space-y-6">
                {steps.map((step, i) => (
                  <div key={i} className="flex gap-4 group">
                    <div className="w-10 h-10 rounded-xl bg-indigo-500/10 flex items-center justify-center shrink-0 border border-indigo-500/10 group-hover:bg-indigo-500/20 transition-colors">
                      {step.icon}
                    </div>
                    <p className="text-sm text-gray-400 group-hover:text-gray-200 transition-colors leading-relaxed pt-1">
                      {step.text}
                    </p>
                  </div>
                ))}
              </div>
            </div>

            <div className="bg-indigo-600/5 border border-indigo-500/10 rounded-3xl p-6">
              <p className="text-xs text-indigo-300 leading-relaxed italic">
                "এই গেটওয়েটি bKash SMS ফরম্যাট অনুযায়ী তৈরি করা হয়েছে। কোনো সমস্যা হলে README.md ফাইলটি চেক করুন।"
              </p>
            </div>
          </motion.div>

        </div>

        {/* Footer */}
        <footer className="mt-24 pt-8 border-t border-white/5 text-center text-gray-600 text-sm">
          <p>Feni Studio © 2024 • Built with Google AI Studio</p>
        </footer>
      </div>
    </div>
  );
}
