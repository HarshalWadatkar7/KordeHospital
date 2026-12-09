// Korde Multispeciality Hospital - Production Real-Time Engine

// Global Debounced Mobile Menu Toggle
let lastMenuToggleTime = 0;
window.toggleMobileMenu = function(e) {
    const now = Date.now();
    if (now - lastMenuToggleTime < 200) {
        if (e && e.preventDefault) e.preventDefault();
        return false;
    }
    lastMenuToggleTime = now;

    if (e && e.preventDefault) e.preventDefault();
    if (e && e.stopPropagation) e.stopPropagation();
    
    var mainNav = document.getElementById('mainNav') || document.getElementById('adminMobileMenuDropdown') || document.getElementById('admin3DashMenuBox');
    var menuToggle = document.getElementById('menuToggle') || document.querySelector('.admin-menu-toggle') || document.querySelector('.menu-toggle');
    
    if (mainNav) {
        mainNav.classList.toggle('active');
        if (mainNav.style.display === 'flex') {
            mainNav.style.display = '';
        } else if (mainNav.classList.contains('active') && getComputedStyle(mainNav).display === 'none') {
            mainNav.style.display = 'flex';
        }
        if (menuToggle) {
            var icon = menuToggle.querySelector('i');
            if (icon) {
                if (mainNav.classList.contains('active')) {
                    icon.className = 'fa-solid fa-xmark';
                } else {
                    icon.className = 'fa-solid fa-bars';
                }
            }
        }
    }
    return false;
};

window.toggleAdminMenu = window.toggleMobileMenu;

document.addEventListener('DOMContentLoaded', function() {

    // 1. Live OPD Status Engine
    updateLiveOPDStatus();
    setInterval(updateLiveOPDStatus, 30000); // Check every 30 seconds

    function updateLiveOPDStatus() {
        const opdBadge = document.getElementById('liveOpdStatus');
        if (!opdBadge) return;

        const now = new Date();
        const day = now.getDay(); // 0 = Sunday, 1 = Monday, ..., 4 = Thursday, 6 = Saturday
        const hour = now.getHours();
        const minute = now.getMinutes();
        const currentTimeVal = hour * 60 + minute; // minutes since midnight

        let isOpen = false;
        let statusMessage = '';

        if (day === 4) { // Thursday
            isOpen = false;
            statusMessage = 'OPD Closed Today (Thursday Routine Closure)';
        } else if (day === 0) { // Sunday (Morning 10:00 - 14:00)
            if (currentTimeVal >= 10 * 60 && currentTimeVal <= 14 * 60) {
                isOpen = true;
                statusMessage = 'OPD Open Now (Sunday Session till 2:00 PM)';
            } else {
                isOpen = false;
                statusMessage = 'OPD Closed (Sunday Morning Session 10 AM - 2 PM)';
            }
        } else { // Monday, Tuesday, Wednesday, Friday, Saturday
            const morningStart = 10 * 60; // 10:00 AM
            const morningEnd = 14 * 60;   // 02:00 PM
            const eveningStart = 18 * 60; // 06:00 PM
            const eveningEnd = 20 * 60;   // 08:00 PM

            if (currentTimeVal >= morningStart && currentTimeVal <= morningEnd) {
                isOpen = true;
                statusMessage = 'OPD Open Now (Morning Session till 2:00 PM)';
            } else if (currentTimeVal >= eveningStart && currentTimeVal <= eveningEnd) {
                isOpen = true;
                statusMessage = 'OPD Open Now (Evening Session till 8:00 PM)';
            } else if (currentTimeVal < morningStart) {
                isOpen = false;
                statusMessage = 'OPD Closed (Opens Today at 10:00 AM)';
            } else if (currentTimeVal > morningEnd && currentTimeVal < eveningStart) {
                isOpen = false;
                statusMessage = 'OPD Closed (Opens Evening Session at 6:00 PM)';
            } else {
                isOpen = false;
                statusMessage = 'OPD Closed (Opens Tomorrow at 10:00 AM)';
            }
        }

        if (isOpen) {
            opdBadge.innerHTML = `<span class="live-dot"></span> <span style="color:#6ee7b7;">${statusMessage}</span>`;
            opdBadge.style.borderColor = 'rgba(16, 185, 129, 0.5)';
        } else {
            opdBadge.innerHTML = `<span class="live-dot" style="background:#f87171; animation:none;"></span> <span style="color:#fca5a5;">${statusMessage}</span>`;
            opdBadge.style.borderColor = 'rgba(239, 68, 68, 0.5)';
        }
    }

    // 2. Active Nav Link Highlighter & Close Drawer on Link Click
    const currentPath = window.location.pathname.split('/').pop() || 'index.html';
    const navLinks = document.querySelectorAll('nav a');
    navLinks.forEach(link => {
        const href = link.getAttribute('href');
        if (href === currentPath || (currentPath === '' && href === 'index.html')) {
            link.classList.add('active');
        }
        link.addEventListener('click', function() {
            var mainNav = document.getElementById('mainNav');
            var menuToggle = document.getElementById('menuToggle');
            if (mainNav && mainNav.classList.contains('active')) {
                mainNav.classList.remove('active');
                if (menuToggle) {
                    var icon = menuToggle.querySelector('i');
                    if (icon) icon.className = 'fa-solid fa-bars';
                }
            }
        });
    });

    // 3. Auto Close Mobile Menu when clicking outside header
    document.addEventListener('click', function(e) {
        var mainNav = document.getElementById('mainNav');
        var menuToggle = document.getElementById('menuToggle');
        if (mainNav && mainNav.classList.contains('active')) {
            if (!mainNav.contains(e.target) && !menuToggle.contains(e.target)) {
                mainNav.classList.remove('active');
                if (menuToggle) {
                    var icon = menuToggle.querySelector('i');
                    if (icon) icon.className = 'fa-solid fa-bars';
                }
            }
        }
    });

    // 4. Emergency Popup Controls
    window.openEmergency = function() {
        const popup = document.getElementById('emergencyPopup');
        if (popup) popup.style.display = 'flex';
    };

    window.closeEmergency = function() {
        const popup = document.getElementById('emergencyPopup');
        if (popup) popup.style.display = 'none';
    };

    // Close Modals on click outside
    window.addEventListener('click', function(e) {
        const popup = document.getElementById('emergencyPopup');
        if (e.target === popup) popup.style.display = 'none';

        const lightbox = document.getElementById('lightbox');
        if (e.target === lightbox) lightbox.style.display = 'none';
    });

    // 5. Image Lightbox with Smart Resolution
    window.openImage = function(target) {
        const lightbox = document.getElementById('lightbox');
        const img = document.getElementById('lightboxImage');
        if (!lightbox || !img) return;

        let imageSrc = '';
        if (typeof target === 'string') {
            imageSrc = target;
        } else if (target && target.querySelector && target.querySelector('img')) {
            imageSrc = target.querySelector('img').src;
        } else if (target && target.src) {
            imageSrc = target.src;
        }

        if (imageSrc) {
            img.onerror = function() {
                const filename = imageSrc.split('/').pop();
                if (filename && !img.dataset.failed) {
                    img.dataset.failed = 'true';
                    img.src = 'images/' + filename;
                }
            };
            img.dataset.failed = '';
            img.src = imageSrc;
            lightbox.style.display = 'flex';
        }
    };

    window.closeImage = function() {
        const lightbox = document.getElementById('lightbox');
        if (lightbox) lightbox.style.display = 'none';
    };

    // 6. Interactive Tab Switcher (Symptom Checker / Immunization)
    window.switchTab = function(tabName) {
        const tabs = document.querySelectorAll('.tab-btn');
        const contents = document.querySelectorAll('.tab-content');

        tabs.forEach(tab => tab.classList.remove('active'));
        contents.forEach(content => content.classList.remove('active'));

        const selectedTab = document.getElementById(tabName + 'Tab');
        const selectedContent = document.getElementById(tabName + 'Content');

        if (selectedTab) selectedTab.classList.add('active');
        if (selectedContent) selectedContent.classList.add('active');
    };

    // 7. Interactive Symptom Checker Logic
    window.checkSymptom = function(type) {
        const resultBox = document.getElementById('symptomResult');
        const resultText = document.getElementById('symptomResultText');
        const doctorText = document.getElementById('recommendedDoctor');
        if (!resultBox || !resultText || !doctorText) return;

        let res = '';
        let doc = '';

        if (type === 'fever') {
            res = 'Fever, cold, coughing, or viral infections in children require pediatric evaluation to check vital parameters, hydration, and infection severity.';
            doc = 'Dr. Ankush Ashokrao Korde';
        } else if (type === 'vaccine') {
            res = 'Routine child immunization, booster doses, and growth milestone tracking.';
            doc = 'Dr. Ankush Ashokrao Korde';
        } else if (type === 'pregnancy') {
            res = 'Prenatal care, pregnancy checkup, ANC guidance, and maternal health care.';
            doc = 'Dr. Shweta Ankush Korde';
        } else if (type === 'general') {
            res = 'General physical weakness, fever, stomach disorders, hypertension, or routine adult health checkup.';
            doc = 'Dr. Shweta Ankush Korde';
        } else if (type === 'neuro') {
            res = 'Severe headache, neck/back pain, paralysis/stroke, fits/epilepsy, numbness in limbs, loss of balance, or hydrocephalus.';
            doc = 'Dr. Paresh A. Korde (Neurosurgeon - 3rd Sunday Every Month 12:00 PM - 03:00 PM)';
        }

        resultText.innerText = res;
        doctorText.innerText = 'Recommended Specialist: ' + doc;
        resultBox.style.display = 'block';
    };

    // 8. Pediatric Vaccination Chart Generator
    window.generateVaccineChart = function() {
        const dobInput = document.getElementById('babyDob');
        const chartOutput = document.getElementById('vaxChartOutput');
        if (!dobInput || !dobInput.value || !chartOutput) {
            alert("Please select your baby's birth date.");
            return;
        }

        const dob = new Date(dobInput.value);
        if (isNaN(dob.getTime())) {
            alert('Invalid date entered.');
            return;
        }

        function addDays(date, days) {
            const result = new Date(date);
            result.setDate(result.getDate() + days);
            return result.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
        }

        const birthDateStr = dob.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
        const vax6w = addDays(dob, 42);   // 6 weeks
        const vax10w = addDays(dob, 70);  // 10 weeks
        const vax14w = addDays(dob, 98);  // 14 weeks
        const vax9m = addDays(dob, 270);  // 9 months
        const vax15m = addDays(dob, 450); // 15 months

        chartOutput.innerHTML = `
            <h4 style="color:var(--primary-dark); margin-bottom:12px; font-weight:800;">
                <i class="fa-solid fa-syringe"></i> Child Immunization Schedule for Birth Date: ${birthDateStr}
            </h4>
            <table class="vax-result-table">
                <thead>
                    <tr>
                        <th>Age Milestone</th>
                        <th>Recommended Vaccine</th>
                        <th>Estimated Due Date</th>
                        <th>Consultant Doctor</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td><strong>At Birth</strong></td>
                        <td>BCG, OPV-0, Hepatitis B-1</td>
                        <td>${birthDateStr}</td>
                        <td>Dr. Ankush Korde</td>
                    </tr>
                    <tr>
                        <td><strong>6 Weeks (1.5 Mo)</strong></td>
                        <td>Pentavalent-1, Rota-1, IPV-1, PCV-1</td>
                        <td>${vax6w}</td>
                        <td>Dr. Ankush Korde</td>
                    </tr>
                    <tr>
                        <td><strong>10 Weeks (2.5 Mo)</strong></td>
                        <td>Pentavalent-2, Rota-2</td>
                        <td>${vax10w}</td>
                        <td>Dr. Ankush Korde</td>
                    </tr>
                    <tr>
                        <td><strong>14 Weeks (3.5 Mo)</strong></td>
                        <td>Pentavalent-3, Rota-3, IPV-2, PCV-2</td>
                        <td>${vax14w}</td>
                        <td>Dr. Ankush Korde</td>
                    </tr>
                    <tr>
                        <td><strong>9 Months</strong></td>
                        <td>Measles / MR-1, Vitamin A, PCV-Booster</td>
                        <td>${vax9m}</td>
                        <td>Dr. Ankush Korde</td>
                    </tr>
                    <tr>
                        <td><strong>15 - 18 Months</strong></td>
                        <td>MMR-1, DPT Booster-1, OPV Booster</td>
                        <td>${vax15m}</td>
                        <td>Dr. Ankush Korde</td>
                    </tr>
                </tbody>
            </table>
            <p style="margin-top:12px; font-size:13px; color:var(--text-muted);">
                * Note: Please confirm exact vaccination availability with Dr. Ankush Korde at Korde Multispeciality Hospital, Warud.
            </p>
        `;
        chartOutput.style.display = 'block';
    };

    // 9. FAQ Accordion Toggle
    window.toggleFaq = function(element) {
        const item = element.parentElement;
        item.classList.toggle('active');
    };

    // ==========================================================================
    // 10. STRICT DEVANAGARI SPELLING ENFORCEMENT FOR 'कोरडे' (KORDE)
    // Guarantees Korde is NEVER misspelled as 'कोर्डे' or 'कॉर्डे' during Hindi/Marathi translation
    // ==========================================================================
    function fixKordeDevanagariSpelling(root) {
        if (!root) root = document.body;
        if (!root) return;
        
        const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT, null, false);
        let node;
        while ((node = walker.nextNode())) {
            // Avoid modifying script and style contents
            const parent = node.parentElement;
            if (parent && (parent.tagName === 'SCRIPT' || parent.tagName === 'STYLE')) continue;
            
            let val = node.nodeValue;
            if (val && (val.includes('कोर्डे') || val.includes('कॉर्डे') || val.includes('कोर्डे') || val.includes('कोर्ड'))) {
                node.nodeValue = val
                    .replace(/कोर्डे/g, 'कोरडे')
                    .replace(/कॉर्डे/g, 'कोरडे')
                    .replace(/कोर्ड/g, 'कोरडे');
            }
        }
    }

    // Run on page load
    fixKordeDevanagariSpelling();

    // Observe real-time mutations from Google Translate
    if (window.MutationObserver) {
        const transObserver = new MutationObserver(function(mutations) {
            fixKordeDevanagariSpelling();
        });
        transObserver.observe(document.documentElement, {
            childList: true,
            subtree: true,
            characterData: true
        });
    }

    // Interval heartbeat to catch dynamic translation switches
    setInterval(fixKordeDevanagariSpelling, 600);

});
