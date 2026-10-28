// ==========================================================================
// INTEGRAÇÃO COM BACKEND JAVA SPRING BOOT — TORRE DE RÁDIO DE VARSÓVIA
// ==========================================================================

const API_BASE_URL = 'http://localhost:8080/api';

document.addEventListener('DOMContentLoaded', () => {
  carregarProdutos();
  criarModalCheckout();
});

let produtosCarregados = [];
let itemSelecionado = {
  produtoId: null,
  produtoNome: '',
  variacaoId: null,
  tamanho: '',
  preco: 0
};

/**
 * Busca produtos e seus estoques no endpoint público do Java
 */
async function carregarProdutos() {
  const container = document.getElementById('merch-grid');
  if (!container) return;

  try {
    const resposta = await fetch(`${API_BASE_URL}/produtos`);
    if (!resposta.ok) {
      throw new Error(`Erro HTTP: ${resposta.status}`);
    }

    produtosCarregados = await resposta.json();
    renderizarProdutos(produtosCarregados);

  } catch (erro) {
    console.error('Falha ao conectar com a API:', erro);
    container.innerHTML = `
      <div style="border: 1px dashed var(--red); padding: 20px; color: var(--ink); text-align: center; grid-column: 1 / -1;">
        <p style="font-family: var(--type); color: var(--gold); margin: 0 0 8px;">[STATUS DA TRANSMISSÃO: OFFLINE]</p>
        <p style="margin: 0; font-size: 14px; color: var(--mute);">Não foi possível carregar os produtos do backend. Certifique-se de que a API Java está rodando.</p>
      </div>
    `;
  }
}

/**
 * Renderiza os cards de produtos retornados pelo PostgreSQL
 */
function renderizarProdutos(produtos) {
  const container = document.getElementById('merch-grid');
  if (!container) return;

  if (produtos.length === 0) {
    container.innerHTML = '<p style="font-family: var(--type); color: var(--mute);">Nenhum produto em estoque no momento.</p>';
    return;
  }

  container.innerHTML = produtos.map(prod => {
    const precoFormatado = Number(prod.preco).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

    // Gera opções de tamanhos com base no estoque retornado do banco
    const variacoesHtml = (prod.variacoes || []).map((v, index) => {
      const semEstoque = v.quantidadeEstoque <= 0;
      const selecionado = index === 0 && !semEstoque ? 'selected' : '';
      return `
        <button type="button" 
                class="size-pill ${selecionado} ${semEstoque ? 'out-of-stock' : ''}" 
                data-produto-id="${prod.id}"
                data-variacao-id="${v.id}"
                data-tamanho="${v.tamanho}"
                data-estoque="${v.quantidadeEstoque}"
                ${semEstoque ? 'disabled' : ''}
                onclick="selecionarTamanho(this, ${prod.id}, ${v.id}, '${v.tamanho}', ${prod.preco})">
          ${v.tamanho}
          <small class="stock-hint">${semEstoque ? '(esgotado)' : `${v.quantidadeEstoque} rest.`}</small>
        </button>
      `;
    }).join('');

    // Primeira variação disponível
    const primeiraDisponivel = (prod.variacoes || []).find(v => v.quantidadeEstoque > 0);
    const primeiraId = primeiraDisponivel ? primeiraDisponivel.id : null;
    const primeiroTam = primeiraDisponivel ? primeiraDisponivel.tamanho : '';

    return `
      <div class="item" id="produto-card-${prod.id}">
        <span class="ex" style="background: ${prod.emEstoque ? 'var(--gold)' : 'var(--red)'}; color: #141214; font-weight: bold;">
          ${prod.emEstoque ? 'DISPONÍVEL' : 'ESGOTADO'}
        </span>
        
        <div class="shirt">
          ${prod.imagemUrl
        ? `<img src="http://localhost:8080${prod.imagemUrl}" alt="${prod.nome}" style="max-width: 100%; height: auto; border: 1px solid var(--line);">`
        : `<svg viewBox="0 0 200 220" style="width:70%;color:#f1ece4" role="img" aria-label="${prod.nome}"><use href="#tw"/></svg>`
      }
        </div>

        <h3>${prod.nome}</h3>
        <p class="price">${precoFormatado}</p>

        <div class="size-selector-label" style="font-family: var(--type); font-size: 13px; color: var(--mute); margin-bottom: 8px; text-align: left;">
          ESCOLHA O TAMANHO:
        </div>
        <div class="size-selector-group">
          ${variacoesHtml}
        </div>

        <div class="card-actions" style="margin-top: 20px; display: flex; flex-direction: column; gap: 10px;">
          <button class="btn main" 
                  ${!prod.emEstoque ? 'disabled style="opacity:0.5; cursor:not-allowed;"' : ''}
                  onclick="abrirCheckout(${prod.id}, '${prod.nome.replace(/'/g, "\\'")}', ${primeiraId}, '${primeiroTam}', ${prod.preco})">
            Comprar Agora
          </button>
          <a class="btn" href="https://wa.me/5534900000000?text=Oi!%20Gostaria%20de%20saber%20sobre%20a%20${encodeURIComponent(prod.nome)}" target="_blank" rel="noopener" style="font-size: 14px; padding: 8px;">
            Dúvidas no WhatsApp
          </a>
        </div>
      </div>
    `;
  }).join('');
}

/**
 * Seleciona o botão de tamanho clicado
 */
function selecionarTamanho(botao, produtoId, variacaoId, tamanho, preco) {
  const card = document.getElementById(`produto-card-${produtoId}`);
  if (!card) return;

  card.querySelectorAll('.size-pill').forEach(btn => btn.classList.remove('selected'));
  botao.classList.add('selected');

  // Atualiza ação do botão de compra do card
  const btnComprar = card.querySelector('.btn.main');
  const nome = card.querySelector('h3').innerText;
  btnComprar.setAttribute('onclick', `abrirCheckout(${produtoId}, '${nome.replace(/'/g, "\\'")}', ${variacaoId}, '${tamanho}', ${preco})`);
}

/**
 * Cria dinamicamente a janela modal de Checkout com visual shoegaze
 */
function criarModalCheckout() {
  if (document.getElementById('checkout-modal')) return;

  const modalHtml = `
    <div id="checkout-modal" class="modal-backdrop" style="display:none;">
      <div class="modal-content">
        <button class="modal-close" onclick="fecharCheckout()" aria-label="Fechar">&times;</button>
        
        <div class="eyebrow" style="color: var(--gold); font-family: var(--type); font-size: 13px;">// CHECKOUT SEGURO VIA MERCADO PAGO</div>
        <h3 id="modal-produto-nome" style="font-family: var(--disp); font-size: 28px; text-transform: uppercase; margin: 6px 0 16px;">Camiseta</h3>
        
        <div class="order-summary" style="background: rgba(0,0,0,0.3); border: 1px solid var(--line); padding: 12px; margin-bottom: 20px; font-family: var(--type); font-size: 14px;">
          <div style="display:flex; justify-content:space-between; margin-bottom:4px;">
            <span>Tamanho Selecionado:</span>
            <strong id="modal-tamanho-label" style="color:var(--gold);">M</strong>
          </div>
          <div style="display:flex; justify-content:space-between;">
            <span>Total a Pagar:</span>
            <strong id="modal-preco-label" style="color:var(--ink); font-size:16px;">R$ 0,00</strong>
          </div>
        </div>

        <form id="checkout-form" onsubmit="enviarPedido(event)">
          <div class="form-group">
            <label for="cliente-nome">Nome Completo</label>
            <input type="text" id="cliente-nome" required placeholder="Seu nome">
          </div>

          <div class="form-group">
            <label for="cliente-email">E-mail (para confirmação e código de rastreio)</label>
            <input type="email" id="cliente-email" required placeholder="seu@email.com">
          </div>

          <div class="form-group">
            <label for="cliente-telefone">Telefone / WhatsApp</label>
            <input type="tel" id="cliente-telefone" required placeholder="(34) 99999-9999">
          </div>

          <div class="form-group">
            <label for="cliente-endereco">Endereço de Entrega Completo + CEP</label>
            <input type="text" id="cliente-endereco" required placeholder="Rua, Número, Bairro, Cidade, Estado e CEP">
          </div>

          <div id="checkout-error" style="display:none; color: #ff6b6b; font-family: var(--type); font-size: 13px; margin: 12px 0;"></div>

          <button type="submit" id="btn-finalizar" class="btn main" style="width: 100%; margin-top: 14px;">
            Ir para Pagamento (Mercado Pago)
          </button>
        </form>
      </div>
    </div>
  `;

  document.body.insertAdjacentHTML('beforeend', modalHtml);
}

/**
 * Abre o modal de checkout com os dados da camiseta selecionada
 */
function abrirCheckout(produtoId, produtoNome, variacaoId, tamanho, preco) {
  if (!variacaoId) {
    alert('Por favor, selecione um tamanho disponível.');
    return;
  }

  itemSelecionado = { produtoId, produtoNome, variacaoId, tamanho, preco };

  document.getElementById('modal-produto-nome').innerText = produtoNome;
  document.getElementById('modal-tamanho-label').innerText = tamanho;
  document.getElementById('modal-preco-label').innerText = Number(preco).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

  const erroDiv = document.getElementById('checkout-error');
  erroDiv.style.display = 'none';
  erroDiv.innerText = '';

  const modal = document.getElementById('checkout-modal');
  modal.style.display = 'flex';
}

function fecharCheckout() {
  const modal = document.getElementById('checkout-modal');
  if (modal) modal.style.display = 'none';
}

/**
 * Submete o pedido ao endpoint /api/checkout com Idempotência
 */
async function enviarPedido(event) {
  event.preventDefault();

  const btnFinalizar = document.getElementById('btn-finalizar');
  const erroDiv = document.getElementById('checkout-error');

  btnFinalizar.disabled = true;
  btnFinalizar.innerText = 'Processando com segurança...';
  erroDiv.style.display = 'none';

  // Chave de idempotência única para evitar cobrança duplicada
  const chaveIdempotencia = 'idemp_' + Date.now() + '_' + Math.random().toString(36).substring(2, 9);

  const payload = {
    clienteNome: document.getElementById('cliente-nome').value.trim(),
    clienteEmail: document.getElementById('cliente-email').value.trim(),
    clienteTelefone: document.getElementById('cliente-telefone').value.trim(),
    clienteEndereco: document.getElementById('cliente-endereco').value.trim(),
    itens: [
      {
        produtoId: itemSelecionado.produtoId,
        variacaoId: itemSelecionado.variacaoId,
        quantidade: 1
      }
    ]
  };

  try {
    const resposta = await fetch(`${API_BASE_URL}/checkout`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Idempotency-Key': chaveIdempotencia
      },
      body: JSON.stringify(payload)
    });

    const dados = await resposta.json();

    if (!resposta.ok) {
      throw new Error(dados.mensagem || dados.error || 'Falha ao processar pedido.');
    }

    // Redireciona para o checkout do Mercado Pago
    if (dados.initPoint) {
      btnFinalizar.innerText = 'Redirecionando para o Mercado Pago...';
      window.location.href = dados.initPoint;
    } else {
      alert(`Pedido criado com sucesso! Código: ${dados.codigoReferencia}`);
      fecharCheckout();
    }

  } catch (err) {
    console.error('Erro no checkout:', err);
    erroDiv.innerText = `⚠️ ${err.message}`;
    erroDiv.style.display = 'block';
    btnFinalizar.disabled = false;
    btnFinalizar.innerText = 'Tentar Novamente';
  }
}

