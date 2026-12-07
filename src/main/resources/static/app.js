(function () {
  'use strict';

  var GLYPH = {
    WHITE: { KING: '\u2654', QUEEN: '\u2655', ROOK: '\u2656', BISHOP: '\u2657', KNIGHT: '\u2658', PAWN: '\u2659' },
    BLACK: { KING: '\u265A', QUEEN: '\u265B', ROOK: '\u265C', BISHOP: '\u265D', KNIGHT: '\u265E', PAWN: '\u265F' }
  };
  var STATUS = {
    IN_PROGRESS: '진행 중',
    CHECKMATE: '체크메이트',
    STALEMATE: '스테일메이트',
    FIFTY_MOVE: '50수 규칙 무승부',
    THREEFOLD_REPETITION: '3회 반복 무승부',
    INSUFFICIENT_MATERIAL: '기물 부족 무승부',
    RESIGNATION: '기권'
  };
  var COLOR = { WHITE: '백', BLACK: '흑' };
  var PROMOTIONS = ['QUEEN', 'ROOK', 'BISHOP', 'KNIGHT'];
  var FILES = 'abcdefgh';

  var state = { games: [], game: null, selected: null, pendingPromotion: null, busy: false };

  var $ = function (id) { return document.getElementById(id); };

  function showError(msg) {
    var el = $('error');
    el.textContent = msg || '';
    el.hidden = !msg;
  }

  function api(method, url, body) {
    var opts = { method: method, headers: {} };
    if (body !== undefined) {
      opts.headers['Content-Type'] = 'application/json';
      opts.body = JSON.stringify(body);
    }
    return fetch(url, opts).then(function (res) {
      return res.json().catch(function () { return null; }).then(function (json) {
        if (!res.ok || !json || (json.status && json.status >= 400)) {
          throw new Error((json && json.message) || '요청에 실패했습니다. (' + res.status + ')');
        }
        return json.data;
      });
    });
  }

  function guard(promise) {
    showError('');
    return promise.catch(function (e) { showError(e.message); });
  }

  function hashId() {
    var m = /^#(\d+)$/.exec(location.hash);
    return m ? Number(m[1]) : null;
  }

  function loadGames() {
    return guard(api('GET', '/api/games').then(function (list) {
      state.games = list || [];
      renderGames();
    }));
  }

  function openGame(id) {
    return guard(api('GET', '/api/games/' + id).then(setGame));
  }

  function setGame(game) {
    state.game = game;
    state.selected = null;
    state.pendingPromotion = null;
    if (hashId() !== game.id) { location.hash = '#' + game.id; }
    render();
    return loadGames();
  }

  function newGame() {
    return guard(api('POST', '/api/games').then(setGame));
  }

  function statusText(g) {
    return STATUS[g.status] || g.status;
  }

  function renderGames() {
    var ul = $('games');
    ul.textContent = '';
    state.games.forEach(function (s) {
      var li = document.createElement('li');
      if (state.game && state.game.id === s.id) { li.className = 'current'; }
      var b = document.createElement('button');
      b.type = 'button';
      var text = '#' + s.id + ' ' + (STATUS[s.status] || s.status);
      if (s.winner) { text += ' (' + COLOR[s.winner] + ' 승)'; }
      text += ' · ' + s.moveCount + '수';
      b.textContent = text;
      b.addEventListener('click', function () { openGame(s.id); });
      li.appendChild(b);
      ul.appendChild(li);
    });
  }

  function movesFrom(sq) {
    return state.game.legalMoves.filter(function (m) { return m.from === sq; });
  }

  function onSquareClick(sq) {
    var g = state.game;
    if (!g || g.status !== 'IN_PROGRESS' || state.busy) { return; }
    state.pendingPromotion = null;
    if (state.selected) {
      var hits = g.legalMoves.filter(function (m) { return m.from === state.selected && m.to === sq; });
      if (hits.length) {
        var promo = hits.filter(function (m) { return m.promotion; });
        if (promo.length) {
          state.pendingPromotion = { from: state.selected, to: sq };
          render();
        } else {
          sendMove(state.selected, sq, null);
        }
        return;
      }
    }
    var p = g.board[sq];
    state.selected = (p && p.color === g.turn && movesFrom(sq).length) ? sq : null;
    render();
  }

  function sendMove(from, to, promotion) {
    state.busy = true;
    return guard(api('POST', '/api/games/' + state.game.id + '/moves', { from: from, to: to, promotion: promotion })
      .then(setGame)).then(function () {
      state.busy = false;
      render();
    });
  }

  function resign() {
    var g = state.game;
    if (!g || g.status !== 'IN_PROGRESS') { return; }
    guard(api('POST', '/api/games/' + g.id + '/resign', { color: g.turn }).then(setGame));
  }

  function renderBoard() {
    var g = state.game;
    var el = $('board');
    el.textContent = '';
    if (!g) { return; }
    var last = g.moves.length ? g.moves[g.moves.length - 1] : null;
    var lastFrom = last && last.slice(0, 2);
    var lastTo = last && last.slice(2, 4);
    var targets = {};
    if (state.selected) {
      movesFrom(state.selected).forEach(function (m) { targets[m.to] = true; });
    }
    var kingSq = null;
    if (g.inCheck) {
      Object.keys(g.board).forEach(function (k) {
        var p = g.board[k];
        if (p.type === 'KING' && p.color === g.turn) { kingSq = k; }
      });
    }
    for (var r = 8; r >= 1; r--) {
      for (var f = 0; f < 8; f++) {
        var sq = FILES[f] + r;
        var d = document.createElement('div');
        var cls = 'sq ' + ((f + r) % 2 === 1 ? 'light' : 'dark');
        var p = g.board[sq];
        if (sq === lastFrom || sq === lastTo) { cls += ' last'; }
        if (sq === kingSq) { cls += ' check'; }
        if (sq === state.selected) { cls += ' selected'; }
        if (targets[sq]) { cls += ' target' + (p ? ' occupied' : ''); }
        if (g.status === 'IN_PROGRESS' && (targets[sq] || (p && p.color === g.turn && movesFrom(sq).length))) { cls += ' movable'; }
        d.className = cls;
        d.dataset.square = sq;
        if (p) {
          var s = document.createElement('span');
          s.className = p.color === 'WHITE' ? 'w' : 'b';
          s.textContent = GLYPH[p.color][p.type];
          d.appendChild(s);
        }
        if (f === 0) { d.appendChild(coord('rank', String(r))); }
        if (r === 1) { d.appendChild(coord('file', FILES[f])); }
        (function (q) { d.addEventListener('click', function () { onSquareClick(q); }); })(sq);
        el.appendChild(d);
      }
    }
  }

  function coord(kind, text) {
    var c = document.createElement('span');
    c.className = 'coord ' + kind;
    c.textContent = text;
    return c;
  }

  function renderPromotion() {
    var el = $('promotion');
    el.textContent = '';
    var pp = state.pendingPromotion;
    el.hidden = !pp;
    if (!pp) { return; }
    var legal = state.game.legalMoves.filter(function (m) { return m.from === pp.from && m.to === pp.to; })
      .map(function (m) { return m.promotion; });
    PROMOTIONS.filter(function (t) { return legal.indexOf(t) >= 0; }).forEach(function (t) {
      var b = document.createElement('button');
      b.type = 'button';
      b.textContent = GLYPH[state.game.turn][t];
      b.title = t;
      b.addEventListener('click', function () { sendMove(pp.from, pp.to, t); });
      el.appendChild(b);
    });
    var c = document.createElement('button');
    c.type = 'button';
    c.className = 'cancel';
    c.textContent = '취소';
    c.addEventListener('click', function () { state.pendingPromotion = null; render(); });
    el.appendChild(c);
  }

  function row(dl, k, v) {
    var dt = document.createElement('dt');
    dt.textContent = k;
    var dd = document.createElement('dd');
    dd.textContent = v;
    dl.appendChild(dt);
    dl.appendChild(dd);
  }

  function renderInfo() {
    var g = state.game;
    var info = $('info');
    info.textContent = '';
    $('moves').textContent = '';
    $('resign').hidden = !g || g.status !== 'IN_PROGRESS';
    if (!g) { info.textContent = '게임을 선택하거나 새 게임을 시작하세요.'; return; }
    var dl = document.createElement('dl');
    row(dl, '게임', '#' + g.id);
    row(dl, '차례', COLOR[g.turn] + (g.inCheck && g.status === 'IN_PROGRESS' ? ' (체크)' : ''));
    row(dl, '상태', statusText(g));
    row(dl, '승자', g.winner ? COLOR[g.winner] : '-');
    row(dl, '점수 (백)', String(g.score.WHITE));
    row(dl, '점수 (흑)', String(g.score.BLACK));
    info.appendChild(dl);
    var ol = $('moves');
    for (var i = 0; i < g.moves.length; i += 2) {
      var li = document.createElement('li');
      li.textContent = (i / 2 + 1) + '. ' + g.moves[i] + (g.moves[i + 1] ? ' ' + g.moves[i + 1] : '');
      ol.appendChild(li);
    }
    ol.scrollTop = ol.scrollHeight;
  }

  function render() {
    renderBoard();
    renderPromotion();
    renderInfo();
    renderGames();
  }

  function init() {
    $('new-game').addEventListener('click', newGame);
    $('resign').addEventListener('click', resign);
    window.addEventListener('hashchange', function () {
      var id = hashId();
      if (id && (!state.game || state.game.id !== id)) { openGame(id); }
    });
    render();
    loadGames();
    var id = hashId();
    if (id) { openGame(id); }
  }

  init();
})();
