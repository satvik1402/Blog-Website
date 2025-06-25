// blog-actions.js
// Handles AJAX for comment and like actions on show-blog.html and show-all-blogs.html

document.addEventListener('DOMContentLoaded', function () {
    // Handle comment form submissions
    document.querySelectorAll('.comment-form').forEach(form => {
        form.addEventListener('submit', function (e) {
            e.preventDefault();
            const action = form.getAttribute('action') || form.action;
            const formData = new FormData(form);
            fetch(action, {
                method: 'POST',
                body: formData,
            })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    let commentsList = form.closest('.blog-card, .comments-preview, .row, .col-12').querySelector('.comments-list');
                    if (!commentsList) {
                        // Find the 'No comments yet' message and remove/hide it
                        const noCommentsMsg = form.closest('.comments-section, .comments-preview, .blog-card, .col-12').querySelector('.text-muted');
                        if (noCommentsMsg) noCommentsMsg.style.display = 'none';
                        // Create the <ul> element
                        commentsList = document.createElement('ul');
                        commentsList.className = 'list-group mb-3 comments-list';
                        // Insert the new <ul> before the comment form
                        form.parentNode.insertBefore(commentsList, form);
                    }
                    if (commentsList && data.commentHtml) {
                        commentsList.insertAdjacentHTML('beforeend', data.commentHtml);
                    }
                    form.reset();
                } else {
                    alert(data.message || 'Failed to add comment');
                }
            })
            .catch(() => alert('Error submitting comment.'));
        });
    });

    // Handle like form submissions (AJAX)
    document.querySelectorAll('.like-form').forEach(form => {
        form.addEventListener('submit', function (e) {
            e.preventDefault();
            const btn = form.querySelector('.like-btn');
            const action = btn ? btn.getAttribute('data-action') : form.getAttribute('action') || form.action;
            fetch(action, { method: 'POST' })
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        // Update like count in UI
                        const likeCount = form.closest('.blog-card, .col-12').querySelector('.like-count');
                        if (likeCount && typeof data.newLikeCount !== 'undefined') {
                            likeCount.textContent = data.newLikeCount;
                        }
                        if (btn && typeof data.liked !== 'undefined') {
                            btn.classList.toggle('liked', data.liked);
                            const icon = btn.querySelector('i');
                            if (icon) {
                                icon.className = data.liked ? 'fas fa-heart' : 'far fa-heart';
                            }
                        }
                    } else {
                        alert(data.message || 'Failed to like post');
                    }
                })
                .catch(() => alert('Error liking post.'));
        });
    });
});
