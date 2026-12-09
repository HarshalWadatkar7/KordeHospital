/**
 * KORDE HOSPITAL VIRTUAL ASSISTANT (CAREBOT)
 * Comprehensive AI-powered interactive chatbot for patients & visitors
 */
(function() {
    // Prevent duplicate injection
    if (document.getElementById('kordeChatbotContainer')) return;

    // Chatbot HTML Structure
    const chatbotHtml = `
    <div id="kordeChatbotContainer" class="korde-chatbot-container">
        <!-- CHAT TRIGGER BUTTON & WELCOME BUBBLE -->
        <div id="chatbotGreetingBubble" class="chatbot-greeting-bubble" onclick="openKordeChatbot()">
            <span>👋 Namaste! How can I help you today?</span>
            <button class="greeting-close" onclick="closeGreetingBubble(event)">&times;</button>
        </div>

        <button id="chatbotTriggerBtn" class="chatbot-trigger-btn" onclick="toggleKordeChatbot()" aria-label="Open Hospital Assistant">
            <span class="chatbot-badge">1</span>
            <i class="fa-solid fa-comments chatbot-icon-open"></i>
            <i class="fa-solid fa-xmark chatbot-icon-close" style="display:none;"></i>
        </button>

        <!-- CHAT WINDOW -->
        <div id="kordeChatWindow" class="korde-chat-window" style="display:none;">
            <!-- CHAT HEADER -->
            <div class="korde-chat-header">
                <div class="chat-header-info">
                    <div class="chat-bot-avatar">
                        <i class="fa-solid fa-hospital-user"></i>
                        <span class="avatar-online-dot"></span>
                    </div>
                    <div>
                        <h4>Korde CareBot</h4>
                        <p><i class="fa-solid fa-circle"></i> Online | Hospital Assistant</p>
                    </div>
                </div>
                <div class="chat-header-actions">
                    <button onclick="toggleKordeChatbot()" title="Minimize Chat" class="chat-action-btn"><i class="fa-solid fa-minus"></i></button>
                    <button onclick="closeKordeChatbot()" title="Close Chat" class="chat-action-btn"><i class="fa-solid fa-xmark"></i></button>
                </div>
            </div>

            <!-- CHAT BODY -->
            <div id="kordeChatMessages" class="korde-chat-messages">
                <!-- Welcome Bot Message -->
                <div class="chat-msg bot-msg">
                    <div class="msg-avatar"><i class="fa-solid fa-user-doctor"></i></div>
                    <div class="msg-bubble">
                        <p><strong>Namaste &amp; Welcome to KORDE MULTISPECIALITY!</strong></p>
                        <p>I am your 24/7 Virtual Healthcare Assistant. How can I assist you today?</p>
                        <span class="msg-time">Just now</span>
                    </div>
                </div>

                <!-- Quick Action Chips -->
                <div class="chat-quick-chips" id="chatQuickChips">
                    <button type="button" onclick="sendChatPrompt('Book OPD Appointment')">📅 Book Appointment</button>
                    <button type="button" onclick="sendChatPrompt('OPD Timings')">⏰ OPD Hours &amp; Days</button>
                    <button type="button" onclick="sendChatPrompt('Doctors Details')">👨‍⚕️ Our Specialists</button>
                    <button type="button" onclick="sendChatPrompt('Suvarnaprashan')">👶 Suvarnaprashan Sanskar</button>
                    <button type="button" onclick="sendChatPrompt('Maternity Care')">🤰 Delivery &amp; Maternity</button>
                    <button type="button" onclick="sendChatPrompt('Location & Directions')">📍 Hospital Location</button>
                    <button type="button" onclick="sendChatPrompt('OPD Desk Contact')">📞 OPD Desk (9403106464)</button>
                    <button type="button" onclick="sendChatPrompt('Emergency Contact')">🚨 Emergency Line</button>
                </div>
            </div>

            <!-- CHAT INPUT -->
            <div class="korde-chat-footer">
                <form id="kordeChatForm" onsubmit="handleChatSubmit(event)">
                    <input type="text" id="kordeChatInput" placeholder="Type your medical query or question..." autocomplete="off">
                    <button type="submit" id="chatSendBtn" aria-label="Send Message"><i class="fa-solid fa-paper-plane"></i></button>
                </form>
            </div>
        </div>
    </div>
    `;

    // Append to Body
    const wrapper = document.createElement('div');
    wrapper.innerHTML = chatbotHtml;
    document.body.appendChild(wrapper.firstElementChild);

    // Auto show greeting bubble after 1.8 seconds on first load
    setTimeout(function() {
        const bubble = document.getElementById('chatbotGreetingBubble');
        if (bubble && !sessionStorage.getItem('korde_greeting_dismissed')) {
            bubble.classList.add('show-bubble');
        }
    }, 1800);
})();

// Toggle Chatbot Window
function toggleKordeChatbot() {
    const win = document.getElementById('kordeChatWindow');
    const openIcon = document.querySelector('.chatbot-icon-open');
    const closeIcon = document.querySelector('.chatbot-icon-close');
    const bubble = document.getElementById('chatbotGreetingBubble');

    if (bubble) bubble.style.display = 'none';

    if (win.style.display === 'none' || win.style.display === '') {
        win.style.display = 'flex';
        if (openIcon) openIcon.style.display = 'none';
        if (closeIcon) closeIcon.style.display = 'block';
        document.getElementById('kordeChatInput').focus();
    } else {
        win.style.display = 'none';
        if (openIcon) openIcon.style.display = 'block';
        if (closeIcon) closeIcon.style.display = 'none';
    }
}

function openKordeChatbot() {
    const win = document.getElementById('kordeChatWindow');
    const bubble = document.getElementById('chatbotGreetingBubble');
    if (bubble) bubble.style.display = 'none';
    win.style.display = 'flex';
    document.querySelector('.chatbot-icon-open').style.display = 'none';
    document.querySelector('.chatbot-icon-close').style.display = 'block';
    document.getElementById('kordeChatInput').focus();
}

function closeKordeChatbot() {
    document.getElementById('kordeChatWindow').style.display = 'none';
    document.querySelector('.chatbot-icon-open').style.display = 'block';
    document.querySelector('.chatbot-icon-close').style.display = 'none';
}

function closeGreetingBubble(e) {
    if (e) e.stopPropagation();
    const bubble = document.getElementById('chatbotGreetingBubble');
    if (bubble) bubble.style.display = 'none';
    sessionStorage.setItem('korde_greeting_dismissed', 'true');
}

// Send quick prompt
function sendChatPrompt(promptText) {
    appendUserMessage(promptText);
    generateBotResponse(promptText);
}

// Handle Form Submit
function handleChatSubmit(e) {
    e.preventDefault();
    const input = document.getElementById('kordeChatInput');
    const text = input.value.trim();
    if (!text) return;
    input.value = '';
    appendUserMessage(text);
    generateBotResponse(text);
}

// Append User Message to UI
function appendUserMessage(text) {
    const container = document.getElementById('kordeChatMessages');
    const time = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    const msg = document.createElement('div');
    msg.className = 'chat-msg user-msg';
    msg.innerHTML = `
        <div class="msg-bubble">
            <p>${escapeChatHtml(text)}</p>
            <span class="msg-time">${time}</span>
        </div>
    `;
    container.appendChild(msg);
    container.scrollTop = container.scrollHeight;
}

// Append Bot Message to UI
function appendBotMessage(htmlContent) {
    const container = document.getElementById('kordeChatMessages');
    const time = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    const msg = document.createElement('div');
    msg.className = 'chat-msg bot-msg';
    msg.innerHTML = `
        <div class="msg-avatar"><i class="fa-solid fa-user-doctor"></i></div>
        <div class="msg-bubble">
            ${htmlContent}
            <span class="msg-time">${time}</span>
        </div>
    `;
    container.appendChild(msg);
    container.scrollTop = container.scrollHeight;
}

// Smart Response Engine (Hinglish, Hindi, Marathi, English)
function generateBotResponse(query) {
    const q = query.toLowerCase();

    // Show typing indicator
    const container = document.getElementById('kordeChatMessages');
    const typing = document.createElement('div');
    typing.className = 'chat-msg bot-msg typing-indicator';
    typing.id = 'chatTypingIndicator';
    typing.innerHTML = `
        <div class="msg-avatar"><i class="fa-solid fa-user-doctor"></i></div>
        <div class="msg-bubble" style="padding:10px 16px;">
            <span class="dot"></span><span class="dot"></span><span class="dot"></span>
        </div>
    `;
    container.appendChild(typing);
    container.scrollTop = container.scrollHeight;

    setTimeout(function() {
        const typingEl = document.getElementById('chatTypingIndicator');
        if (typingEl) typingEl.remove();

        let reply = "";

        if (q.includes('timing') || q.includes('time') || q.includes('kab') || q.includes('hours') || q.includes('schedule') || q.includes('khula') || q.includes('closed') || q.includes('sunday') || q.includes('thursday')) {
            reply = `
                <p><strong>🕒 Hospital OPD Timings:</strong></p>
                <ul style="margin:6px 0; padding-left:18px; font-size:13px; line-height:1.6;">
                    <li><strong>Mon to Wed, Fri &amp; Sat:</strong> Morning 10:00 AM - 02:00 PM | Evening 06:00 PM - 08:00 PM</li>
                    <li><strong>Sunday:</strong> Morning 10:00 AM - 02:00 PM</li>
                    <li><strong>Thursday:</strong> Closed (Routine weekly closure)</li>
                    <li><strong>Token Registration Desk:</strong> 10:00-11:00 AM &amp; 04:00-05:00 PM</li>
                </ul>
                <a href="tel:9403106464" class="chat-btn-action"><i class="fa-solid fa-phone"></i> Call OPD Desk: 9403106464</a>
            `;
        } else if (q.includes('book') || q.includes('appointment') || q.includes('token') || q.includes('register') || q.includes('parchi') || q.includes('slot')) {
            reply = `
                <p><strong>📅 Book OPD Appointment:</strong></p>
                <p>You can book an OPD slot directly through our online appointment system or contact our registration desk:</p>
                <div style="display:flex; flex-direction:column; gap:6px; margin-top:8px;">
                    <a href="appointment.html" class="chat-btn-action" style="background:#075b75;"><i class="fa-solid fa-calendar-check"></i> Open Online Booking Form</a>
                    <a href="tel:9403106464" class="chat-btn-action" style="background:#0d9488;"><i class="fa-solid fa-phone"></i> Call Desk: 9403106464</a>
                    <a href="https://wa.me/919403106464?text=Hello%20Korde%20Hospital,%20I%20want%20to%20book%20an%20OPD%20appointment" target="_blank" class="chat-btn-action" style="background:#25d366;"><i class="fa-brands fa-whatsapp"></i> WhatsApp Booking</a>
                </div>
            `;
        } else if (q.includes('doctor') || q.includes('ankush') || q.includes('shweta') || q.includes('paresh') || q.includes('specialist')) {
            reply = `
                <p><strong>👨‍⚕️ Our Medical Specialists:</strong></p>
                <div style="font-size:13px; line-height:1.6; margin:8px 0;">
                    <p>👶 <strong>Dr. Ankush Ashokrao Korde</strong><br><small>General Physician &amp; Child Health Specialist (Pediatrics)</small></p>
                    <p style="margin-top:6px;">🤰 <strong>Dr. Shweta Ankush Korde</strong><br><small>Gynaecologist &amp; General Physician (Women's Care &amp; Maternity)</small></p>
                    <p style="margin-top:6px;">🧠 <strong>Dr. Paresh A. Korde</strong><br><small>Super Specialist Neurosurgeon (Brain &amp; Spine - Visiting)</small></p>
                </div>
                <a href="doctors.html" class="chat-btn-action"><i class="fa-solid fa-user-doctor"></i> View Doctors Profiles</a>
            `;
        } else if (q.includes('suvarna') || q.includes('swarna') || q.includes('nakshatra') || q.includes('drop') || q.includes('immunity')) {
            reply = `
                <p><strong>✨ Suvarnaprashan Sanskar (Swarnaprashana):</strong></p>
                <p>Classical Ayurvedic immunization drops for infants and children (0 to 16 years), administered on <strong>Pushya Nakshatra</strong> every month.</p>
                <p><strong>Key Benefits:</strong> Boosts natural immunity against seasonal infections, enhances memory, grasping power and healthy growth.</p>
                <a href="blog.html" class="chat-btn-action"><i class="fa-solid fa-book-medical"></i> Read Suvarnaprashan Guide</a>
            `;
        } else if (q.includes('maternity') || q.includes('delivery') || q.includes('pregnant') || q.includes('pregnancy') || q.includes('anc') || q.includes('gynec')) {
            reply = `
                <p><strong>🤰 Mother &amp; Child Care Unit:</strong></p>
                <p>Led by <strong>Dr. Shweta Ankush Korde</strong>, we provide complete prenatal counseling, routine antenatal check-ups (ANC), nutritional guidance, delivery support, and postpartum maternal care.</p>
                <a href="tel:9404064640" class="chat-btn-action"><i class="fa-solid fa-phone"></i> Call Dr. Shweta: 9404064640</a>
            `;
        } else if (q.includes('location') || q.includes('address') || q.includes('kaha') || q.includes('map') || q.includes('warud') || q.includes('rasta') || q.includes('direction')) {
            reply = `
                <p><strong>📍 Hospital Address:</strong></p>
                <p><strong>KORDE MULTISPECIALITY MOTHER &amp; CHILD CARE UNIT</strong><br>Indira Chowk, Ring Road, Warud, District Amravati, Maharashtra - 444906</p>
                <p style="font-size:12px; color:#64748b; margin-top:4px;">Landmark: Near Ring Road, Indira Chowk</p>
                <a href="https://www.google.com/maps/search/?api=1&query=KORDE+MULTISPECIALITY+HOSPITAL+Warud+Amravati+Maharashtra" target="_blank" class="chat-btn-action" style="background:#2563eb;"><i class="fa-solid fa-map-location-dot"></i> Open Google Maps Directions</a>
            `;
        } else if (q.includes('emergency') || q.includes('serious') || q.includes('urgent') || q.includes('accident') || q.includes('night') || q.includes('ambulance')) {
            reply = `
                <p style="color:#dc2626;"><strong>🚨 Emergency Hotline Contacts:</strong></p>
                <p>Immediate 24/7 doctor lines for critical pediatric or maternal emergencies:</p>
                <div style="display:flex; flex-direction:column; gap:6px; margin-top:8px;">
                    <a href="tel:9404064640" class="chat-btn-action" style="background:#dc2626;"><i class="fa-solid fa-phone-volume"></i> Dr. Ankush Korde: 9404064640</a>
                    <a href="tel:9404064640" class="chat-btn-action" style="background:#dc2626;"><i class="fa-solid fa-phone-volume"></i> Dr. Shweta Korde: 9404064640</a>
                    <a href="tel:9403106464" class="chat-btn-action" style="background:#075b75;"><i class="fa-solid fa-hospital"></i> OPD Desk: 9403106464</a>
                </div>
            `;
        } else if (q.includes('contact') || q.includes('phone') || q.includes('number') || q.includes('call') || q.includes('desk') || q.includes('reception')) {
            reply = `
                <p><strong>📞 Hospital Contact Numbers:</strong></p>
                <ul style="margin:6px 0; padding-left:18px; font-size:13px; line-height:1.6;">
                    <li><strong>OPD Registration Desk:</strong> <a href="tel:9403106464">9403106464</a></li>
                    <li><strong>Dr. Ankush Korde:</strong> <a href="tel:9404064640">9404064640</a></li>
                    <li><strong>Dr. Shweta Korde:</strong> <a href="tel:9404064640">9404064640</a></li>
                    <li><strong>WhatsApp Desk:</strong> <a href="https://wa.me/919403106464" target="_blank">9403106464</a></li>
                </ul>
                <a href="https://wa.me/919403106464" target="_blank" class="chat-btn-action" style="background:#25d366;"><i class="fa-brands fa-whatsapp"></i> Chat on WhatsApp</a>
            `;
        } else {
            reply = `
                <p>Thank you for reaching out! For this inquiry, our OPD registration desk will assist you directly:</p>
                <div style="display:flex; flex-direction:column; gap:6px; margin-top:8px;">
                    <a href="tel:9403106464" class="chat-btn-action" style="background:#075b75;"><i class="fa-solid fa-phone"></i> Call OPD Desk: 9403106464</a>
                    <a href="https://wa.me/919403106464?text=${encodeURIComponent(query)}" target="_blank" class="chat-btn-action" style="background:#25d366;"><i class="fa-brands fa-whatsapp"></i> WhatsApp Us</a>
                    <a href="appointment.html" class="chat-btn-action" style="background:#0d9488;"><i class="fa-solid fa-calendar-check"></i> Book OPD Appointment</a>
                </div>
            `;
        }

        appendBotMessage(reply);
    }, 500);
}

function escapeChatHtml(str) {
    return str.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}
