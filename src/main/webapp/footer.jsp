    </div> <!-- Close main-content -->
    <footer class="footer">
        <div class="footer-content">
            <div class="copyright">
                &copy; 2024 PhotoToVideo - Transform your memories
            </div>
            <div class="footer-links">
                <a href="privacy.jsp">Privacy Policy</a>
                <a href="terms.jsp">Terms of Service</a>
                <a href="contact.jsp">Support</a>
            </div>
        </div>
    </footer>
</div> <!-- Close app-container -->

<script>
    // Add active class to current navigation link
    const currentPage = window.location.pathname.split('/').pop();
    document.querySelectorAll('.nav-links a').forEach(link => {
        if (link.getAttribute('href') === currentPage) {
            link.style.color = '#667eea';
            link.style.fontWeight = '600';
        }
    });
</script>
</body>
</html>