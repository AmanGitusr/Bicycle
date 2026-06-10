import React, { useEffect, useMemo, useState } from 'react';
import { api } from './api';

const emptyForm = {
  name: '',
  category: '',
  price: ''
};

function formatCurrency(value) {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0
  }).format(value || 0);
}

function App() {
  const [parts, setParts] = useState([]);
  const [selectedIds, setSelectedIds] = useState([]);
  const [activeCategory, setActiveCategory] = useState('All');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState(null);
  const [error, setError] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);

  const categories = ['All', ...new Set(parts.map((part) => part.category))];
  const filteredParts = activeCategory === 'All'
    ? parts
    : parts.filter((part) => part.category === activeCategory);
  const selectedParts = parts.filter((part) => selectedIds.includes(part.id));

  useEffect(() => {
    loadParts();
  }, []);

  async function loadParts() {
    try {
      setLoading(true);
      setError(null);
      const data = await api.getParts();
      setParts(data);
      setSelectedIds((current) => current.filter((id) => data.some((part) => part.id === id)));
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function toggleSelection(id) {
    setSelectedIds((current) =>
      current.includes(id) ? current.filter((value) => value !== id) : [...current, id]
    );
  }

  async function handleCalculate() {
    if (selectedIds.length === 0) {
      setError('Select at least one part before calculating the price.');
      return;
    }

    try {
      setError(null);
      setMessage(null);
      const data = await api.calculatePrice(selectedIds);
      setResult(data);
      setMessage('Pricing calculated successfully.');
    } catch (err) {
      setError(err.message);
    }
  }

  function startEdit(part) {
    setEditingId(part.id);
    setForm({
      name: part.name,
      category: part.category,
      price: String(part.price)
    });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function resetForm() {
    setEditingId(null);
    setForm(emptyForm);
  }

  async function handleSavePart(event) {
    event.preventDefault();
    try {
      setSaving(true);
      setError(null);
      if (!form.name.trim() || !form.category.trim() || form.price === '') {
        throw new Error('Please fill in the part name, category, and price.');
      }
      const payload = {
        name: form.name.trim(),
        category: form.category.trim(),
        price: Number(form.price)
      };

      if (editingId) {
        await api.updatePart(editingId, payload);
        setMessage('Part updated successfully.');
      } else {
        await api.createPart(payload);
        setMessage('Part added successfully.');
      }

      resetForm();
      await loadParts();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  async function handleDeletePart(id) {
    const part = parts.find((item) => item.id === id);
    const confirmDelete = window.confirm(`Delete ${part?.name || 'this part'}?`);
    if (!confirmDelete) {
      return;
    }

    try {
      setError(null);
      await api.deletePart(id);
      setMessage('Part deleted successfully.');
      if (editingId === id) {
        resetForm();
      }
      setSelectedIds((current) => current.filter((value) => value !== id));
      await loadParts();
    } catch (err) {
      setError(err.message);
    }
  }

  const totalSelected = selectedParts.reduce((sum, part) => sum + (part.price || 0), 0);

  return (
    <div className="app-shell">
      <header className="hero">
        <div className="hero-copy">
          <span className="eyebrow">Hero Cycles</span>
          <h1>Cycle Pricing Engine</h1>
          <p>
            Pick the parts for a bicycle, calculate the live total, and manage the catalog in one sales-friendly screen.
          </p>
          <div className="hero-stats">
            <div>
              <strong>{parts.length}</strong>
              <span>Parts in catalog</span>
            </div>
            <div>
              <strong>{selectedIds.length}</strong>
              <span>Selected components</span>
            </div>
            <div>
              <strong>{formatCurrency(result?.totalPrice ?? totalSelected)}</strong>
              <span>Current total</span>
            </div>
          </div>
        </div>

        <div className="hero-panel">
          <div className="quick-actions">
            <button type="button" className="secondary" onClick={loadParts}>
              Refresh catalog
            </button>
            <button type="button" className="primary" onClick={handleCalculate}>
              Calculate price
            </button>
          </div>
        </div>
      </header>

      {(message || error) && (
        <section className={`notice ${error ? 'error' : 'success'}`}>
          <span>{error || message}</span>
          <button type="button" onClick={() => { setMessage(null); setError(null); }}>
            Dismiss
          </button>
        </section>
      )}

      <main className="layout">
        <section className="card">
          <div className="section-head">
            <div>
              <span className="eyebrow">Build a cycle</span>
              <h2>Select parts</h2>
            </div>
            <div className="chip-row">
              {categories.map((category) => (
                <button
                  key={category}
                  type="button"
                  className={`chip ${activeCategory === category ? 'active' : ''}`}
                  onClick={() => setActiveCategory(category)}
                >
                  {category}
                </button>
              ))}
            </div>
          </div>

          {loading ? (
            <div className="empty-state">Loading parts...</div>
          ) : (
            <div className="parts-grid">
              {filteredParts.map((part) => (
                <label key={part.id} className={`part-item ${selectedIds.includes(part.id) ? 'selected' : ''}`}>
                  <input
                    type="checkbox"
                    checked={selectedIds.includes(part.id)}
                    onChange={() => toggleSelection(part.id)}
                  />
                  <div>
                    <strong>{part.name}</strong>
                    <span>{part.category}</span>
                  </div>
                  <b>{formatCurrency(part.price)}</b>
                </label>
              ))}
            </div>
          )}
        </section>

        <aside className="card summary-card">
          <div className="section-head">
            <div>
              <span className="eyebrow">Price output</span>
              <h2>Breakdown</h2>
            </div>
            <button type="button" className="secondary" onClick={handleCalculate}>
              Recalculate
            </button>
          </div>

          <div className="total-banner">
            <span>Total price</span>
            <strong>{formatCurrency(result?.totalPrice ?? totalSelected)}</strong>
          </div>

          <div className="breakdown-list">
            {(result?.breakdown || selectedParts.map((part) => ({
              partId: part.id,
              partName: part.name,
              category: part.category,
              price: part.price
            }))).length === 0 ? (
              <div className="empty-state">No parts selected yet.</div>
            ) : (
              (result?.breakdown || selectedParts.map((part) => ({
                partId: part.id,
                partName: part.name,
                category: part.category,
                price: part.price
              }))).map((item) => (
                <div key={item.partId} className="breakdown-row">
                  <div>
                    <strong>{item.partName}</strong>
                    <span>{item.category}</span>
                  </div>
                  <b>{formatCurrency(item.price)}</b>
                </div>
              ))
            )}
          </div>
        </aside>

        <section className="card">
          <div className="section-head">
            <div>
              <span className="eyebrow">Catalog admin</span>
              <h2>{editingId ? 'Edit part' : 'Add part'}</h2>
            </div>
          </div>

          <form className="part-form" onSubmit={handleSavePart}>
            <label>
              <span>Part name</span>
              <input
                type="text"
                value={form.name}
                onChange={(event) => setForm({ ...form, name: event.target.value })}
                placeholder="e.g. Aluminium Frame"
              />
            </label>
            <label>
              <span>Category</span>
              <input
                type="text"
                value={form.category}
                onChange={(event) => setForm({ ...form, category: event.target.value })}
                placeholder="e.g. Frame"
              />
            </label>
            <label>
              <span>Price (INR)</span>
              <input
                type="number"
                min="0"
                step="1"
                value={form.price}
                onChange={(event) => setForm({ ...form, price: event.target.value })}
                placeholder="1800"
              />
            </label>
            <div className="form-actions">
              <button type="submit" className="primary" disabled={saving}>
                {saving ? 'Saving...' : editingId ? 'Update part' : 'Add part'}
              </button>
              {editingId && (
                <button type="button" className="secondary" onClick={resetForm}>
                  Cancel edit
                </button>
              )}
            </div>
          </form>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Part</th>
                  <th>Category</th>
                  <th>Price</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {parts.map((part) => (
                  <tr key={part.id}>
                    <td>{part.name}</td>
                    <td>{part.category}</td>
                    <td>{formatCurrency(part.price)}</td>
                    <td className="row-actions">
                      <button type="button" className="link" onClick={() => startEdit(part)}>
                        Edit
                      </button>
                      <button type="button" className="link danger" onClick={() => handleDeletePart(part.id)}>
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      </main>
    </div>
  );
}

export default App;
