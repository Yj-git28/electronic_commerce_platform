/* ============================================================
   电商前台通用脚本 mall.js
   功能：数量加减、购物车勾选与合计、消息自动消失
   ============================================================ */

// 数量加减按钮（事件委托，兼容动态渲染）
document.addEventListener('click', function (e) {
    var btn = e.target.closest('.qty-btn');
    if (!btn) {
        return;
    }
    var box = btn.closest('.qty-inline, .quantity-box');
    var input = box.querySelector('input');
    var val = parseInt(input.value, 10) || 1;
    var max = input.dataset.max ? parseInt(input.dataset.max, 10) : 999999;
    if (btn.dataset.act === 'minus') {
        val = Math.max(1, val - 1);
    }
    if (btn.dataset.act === 'plus') {
        val = Math.min(max, val + 1);
    }
    input.value = val;

    // 购物车中的行内数量框带 data-form，改完自动提交
    if (box.dataset.form) {
        var form = document.getElementById(box.dataset.form);
        if (form) {
            // 同步数量到表单隐藏域
            var numField = form.querySelector('input[name="num"]');
            if (numField) {
                numField.value = val;
            }
            form.submit();
        }
    }
});

// 重新计算购物车选中金额与结算链接
function refreshCart() {
    var checks = document.querySelectorAll('.cart-check');
    var checkAll = document.getElementById('checkAll');
    if (!checks.length) {
        return;
    }
    var total = 0;
    var selected = 0;
    var ids = [];
    checks.forEach(function (c) {
        if (c.checked) {
            total += parseFloat(c.dataset.subtotal);
            selected++;
            ids.push(c.value);
        }
    });

    var totalEl = document.getElementById('selectedTotal');
    if (totalEl) {
        totalEl.textContent = total.toFixed(2);
    }
    var countEl = document.getElementById('selectedCount');
    if (countEl) {
        countEl.textContent = selected;
    }
    var settleBtn = document.getElementById('settleBtn');
    if (settleBtn) {
        settleBtn.href = ids.length
            ? '/before/order/checkout?cartIds=' + ids.join(',')
            : 'javascript:void(0)';
        settleBtn.classList.toggle('btn-primary', ids.length > 0);
        settleBtn.classList.toggle('btn-plain', ids.length === 0);
    }
    if (checkAll) {
        checkAll.checked = (selected === checks.length);
    }
}

// 全选/反选
document.addEventListener('change', function (e) {
    if (e.target.id === 'checkAll') {
        document.querySelectorAll('.cart-check').forEach(function (c) {
            c.checked = e.target.checked;
        });
    }
    if (e.target.classList.contains('cart-check') || e.target.id === 'checkAll') {
        refreshCart();
    }
});

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function () {
    refreshCart();

    // 消息提示 3 秒后自动淡出
    var msg = document.querySelector('.msg-bar');
    if (msg) {
        setTimeout(function () {
            msg.style.transition = 'opacity .6s';
            msg.style.opacity = '0';
            setTimeout(function () {
                msg.style.display = 'none';
            }, 600);
        }, 3000);
    }
});
